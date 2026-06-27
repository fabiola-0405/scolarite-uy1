package cm.uy1.scolarite.dao;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Fournit une connexion JDBC vers la base de test {@code scolarite_test} du conteneur MySQL
 * lancé par {@code docker compose} (hôte 3307).
 *
 * <p>La base {@code scolarite_test} doit exister (créée une fois par l'administrateur :
 * {@code docker exec scolarite-mysql mysql -uroot -proot -e "CREATE DATABASE scolarite_test;
 * GRANT ALL ON scolarite_test.* TO 'scolarite'@'%';"}). Le schéma est (ré)appliqué
 * automatiquement à chaque exécution via {@code CREATE TABLE IF NOT EXISTS}.</p>
 *
 * <p>Les paramètres de connexion sont surchargeables par variables d'environnement
 * ({@code DB_TEST_URL}, {@code DB_TEST_USER}, {@code DB_TEST_PASSWORD}) pour s'adapter à un
 * autre environnement d'intégration.</p>
 */
public final class TestDatabase {

    private static final String URL = env("DB_TEST_URL",
        "jdbc:mysql://localhost:3307/scolarite_test"
        + "?useSSL=false&allowPublicKeyRetrieval=true"
        + "&serverTimezone=Africa/Douala&characterEncoding=utf8");
    private static final String USER = env("DB_TEST_USER", "scolarite");
    private static final String PASSWORD = env("DB_TEST_PASSWORD", "scolarite");

    private static Connection connection;

    private TestDatabase() {}

    /** Connexion partagée vers la base de test, schéma garanti présent. */
    public static synchronized Connection connexion() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            appliquerSchema(connection);
        }
        return connection;
    }

    /** Vide toutes les tables (ordre compatible avec les clés étrangères). */
    public static void nettoyer() throws SQLException {
        try (Statement st = connexion().createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String table : new String[]{"notes", "etudiants", "unites_enseignement",
                    "filieres", "annees_academiques"}) {
                st.execute("DELETE FROM " + table);
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private static void appliquerSchema(Connection conn) throws SQLException {
        String schema = lireRessource("/db/schema.sql");
        try (Statement st = conn.createStatement()) {
            for (String instruction : schema.split(";")) {
                String s = instruction.trim();
                if (s.isEmpty()) continue;
                String haut = s.toUpperCase();
                if (haut.startsWith("CREATE DATABASE") || haut.startsWith("USE ")) continue;
                st.execute(s);
            }
        }
    }

    private static String lireRessource(String chemin) {
        try (InputStream in = TestDatabase.class.getResourceAsStream(chemin)) {
            if (in == null) throw new IllegalStateException("Ressource introuvable : " + chemin);
            return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new IllegalStateException("Lecture du schéma de test impossible.", e);
        }
    }

    private static String env(String cle, String defaut) {
        String v = System.getenv(cle);
        return (v == null || v.isBlank()) ? defaut : v;
    }
}
