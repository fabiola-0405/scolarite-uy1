# Équipe Persistance & Données

**Membres :** 2 étudiants  
**Périmètre :** `dao/` (interfaces + impls + connexion) · `src/main/resources/db/schema.sql`

## Responsabilités

Implémenter toutes les opérations CRUD vers MySQL via JDBC.  
Aucune logique métier ici — les DAO ne calculent pas de moyennes, ne déterminent pas de statuts.

**Contrat envers les autres équipes :**
- Fournir les interfaces `IEtudiantDAO`, `INoteDAO`, `IUEDAO` avant que le Service commence
- Fournir `DatabaseConnection` opérationnel avant toute intégration
- Garantir que toutes les requêtes utilisent `PreparedStatement` (jamais de concaténation SQL)
- Fermer proprement `ResultSet`, `PreparedStatement` dans des blocs `finally` ou `try-with-resources`

---

## Fichiers assignés

| Fichier | Membre |
|---|---|
| `DatabaseConnection.java` | Membre 4 |
| `DAOException.java` | Membre 4 |
| `IEtudiantDAO.java` | Membre 4 |
| `EtudiantDAOImpl.java` | Membre 4 |
| `IReferenceDAO.java` | Membre 4 |
| `ReferenceDAOImpl.java` | Membre 4 |
| `INoteDAO.java` | Membre 5 |
| `NoteDAOImpl.java` | Membre 5 |
| `IUEDAO.java` | Membre 5 |
| `UEDAOImpl.java` | Membre 5 |
| `src/main/resources/db/schema.sql` | Membre 5 |
| `src/main/resources/config.properties.example` | Membre 4 |

`IReferenceDAO` remplace l'ancien `ISemestreDAO` : il fournit les listes de référence
(filières, années académiques) qui alimentent les `JComboBox` de l'IHM. La table `semestres`
n'existe plus — le semestre est un attribut `int` de l'UE.

---

## Spécifications

### `DatabaseConnection.java` — Singleton

```java
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws DAOException {
        // Charger depuis config.properties (classpath)
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/config.properties")) {
            props.load(in);
        } catch (IOException e) { /* ... */ }

        String url = "jdbc:mysql://" + props.getProperty("db.host")
                   + ":" + props.getProperty("db.port")
                   + "/" + props.getProperty("db.name")
                   + "?useSSL=false&serverTimezone=Africa/Douala&characterEncoding=utf8";
        try {
            this.connection = DriverManager.getConnection(
                url,
                props.getProperty("db.user"),
                props.getProperty("db.password")
            );
        } catch (SQLException e) {
            throw new DAOException("Connexion DB impossible", e);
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
            }
        } catch (SQLException e) {
            throw new DAOException("Vérification connexion échouée", e);
        }
        return connection;
    }

    public void fermer() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException ignored) {}
    }
}
```

### `DAOException.java`

```java
public class DAOException extends Exception {
    private final int sqlErrorCode;

    public DAOException(String message, SQLException cause) {
        super(message, cause);
        this.sqlErrorCode = cause.getErrorCode();
    }

    public DAOException(String message) {
        super(message);
        this.sqlErrorCode = 0;
    }

    public int getSqlErrorCode() { return sqlErrorCode; }

    // Code MySQL 1062 = Duplicate entry
    public boolean isDuplicateKey() { return sqlErrorCode == 1062; }
}
```

### `IEtudiantDAO.java`

```java
public interface IEtudiantDAO {
    void           inserer(Etudiant e)         throws DAOException;
    List<Etudiant> lireTous()                  throws DAOException;
    Etudiant       lireParId(int id)           throws DAOException;
    Etudiant       lireParMatricule(String m)  throws DAOException;
    void           mettreAJour(Etudiant e)     throws DAOException;
    void           supprimer(int id)           throws DAOException;
    List<Etudiant> rechercher(String query)    throws DAOException;
    // rechercher : LIKE %query% sur nom, prenom, matricule
}
```

### `INoteDAO.java`

Les notes sont toujours requêtées dans le contexte (UE, année, session).

```java
public interface INoteDAO {
    void            inserer(Note n)                                       throws DAOException;
    List<Note>      lireParUE(int ueId, int anneeId, Session session)     throws DAOException;
    List<Note>      lireParEtudiant(int etudiantId)                       throws DAOException;
    Note            lireUnique(int etudiantId, int ueId,
                        int anneeId, Session session)                     throws DAOException;
    void            mettreAJour(Note n)                                   throws DAOException;
    void            supprimer(int id)                                     throws DAOException;
    StatistiquesUE  getStatistiques(int ueId, int anneeId, Session session) throws DAOException;
    // getStatistiques utilise COUNT/AVG/MAX/MIN côté SQL
}
```

### `IUEDAO.java`

```java
public interface IUEDAO {
    void                    inserer(UniteEnseignement ue)               throws DAOException;
    List<UniteEnseignement> lireTous()                                  throws DAOException;
    // UEs proposables pour un étudiant : même filière + même niveau
    List<UniteEnseignement> lireParFiliereNiveau(int filiereId,
                                Niveau niveau)                          throws DAOException;
    void                    mettreAJour(UniteEnseignement ue)           throws DAOException;
    void                    supprimer(int id)                           throws DAOException;
}
```

### `IReferenceDAO.java`

```java
public interface IReferenceDAO {
    List<Filiere>          lireFilieres()         throws DAOException;
    List<AnneeAcademique>  lireAnnees()           throws DAOException;
}
```

### Pattern d'implémentation (à respecter dans tous les DAOImpl)

```java
// Exemple : EtudiantDAOImpl.inserer()
@Override
public void inserer(Etudiant e) throws DAOException {
    String sql = "INSERT INTO etudiants "
               + "(matricule, nom, prenom, filiere_id, niveau, date_naissance) "
               + "VALUES (?, ?, ?, ?, ?, ?)";
    try (PreparedStatement ps = conn.getConnection().prepareStatement(
             sql, Statement.RETURN_GENERATED_KEYS)) {
        ps.setString(1, e.getMatricule());
        ps.setString(2, e.getNom());
        ps.setString(3, e.getPrenom());
        ps.setInt(4, e.getFiliere().getId());
        ps.setString(5, e.getNiveau().name());          // enum Niveau → "L3"
        ps.setDate(6, e.getDateNaissance() != null
            ? Date.valueOf(e.getDateNaissance()) : null);
        ps.executeUpdate();
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) e.setId(keys.getInt(1));
        }
    } catch (SQLException ex) {
        throw new DAOException("Erreur insertion étudiant", ex);
    }
}
```

---

## Points de vigilance

1. **`try-with-resources` obligatoire** sur `PreparedStatement` et `ResultSet`
2. **`getStatistiques()`** dans `NoteDAOImpl` : utiliser la requête SQL de `docs/database.md` — ne pas recalculer en Java
3. **`lireParUE()`** doit faire un JOIN sur `etudiants` pour remplir `note.getEtudiant()` — pas de requête N+1
4. **Ordre FK** dans `schema.sql` : respecter l'ordre de création (annees → filieres → etudiants → unites\_enseignement → notes)
5. **Enums stockés en VARCHAR** : utiliser `enum.name()` à l'écriture et `Enum.valueOf()` à la lecture (`Niveau`, `Statut`, `Mention`, `Session`)
