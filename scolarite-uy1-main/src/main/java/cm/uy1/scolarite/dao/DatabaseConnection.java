package cm.uy1.scolarite.dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws DAOException {
        Properties props = chargerConfiguration();
        String url = "jdbc:mysql://" + props.getProperty("db.host")
                + ":" + props.getProperty("db.port")
                + "/" + props.getProperty("db.name")
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Africa/Douala&characterEncoding=utf8";
        try {
            this.connection = DriverManager.getConnection(
                    url, props.getProperty("db.user"), props.getProperty("db.password"));
            Runtime.getRuntime().addShutdownHook(new Thread(this::fermer));
        } catch (SQLException e) {
            throw new DAOException("Connexion à la base de données impossible.", e);
        }
    }

    public static synchronized DatabaseConnection getInstance() throws DAOException {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() throws DAOException {
        try {
            if (connection == null || connection.isClosed()) {
                instance = new DatabaseConnection();
                return instance.connection;
            }
        } catch (SQLException e) {
            throw new DAOException("Vérification de la connexion échouée.", e);
        }
        return connection;
    }

    public void fermer() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) { }
    }

    private Properties chargerConfiguration() throws DAOException {
        Properties props = new Properties();

        String chemin = System.getProperty("scolarite.config");
        File externe = (chemin != null && !chemin.isBlank())
                ? new File(chemin) : new File("config.properties");
        if (externe.isFile()) {
            try (InputStream in = new FileInputStream(externe)) {
                props.load(in);
                return props;
            } catch (IOException e) {
                throw new DAOException("Lecture de " + externe.getPath() + " impossible.");
            }
        }

        try (InputStream in = getClass().getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new DAOException("Configuration introuvable. Copiez "
                        + "config.properties.example en config.properties (répertoire courant "
                        + "ou src/main/resources).");
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new DAOException("Lecture de config.properties impossible.");
        }
    }
}