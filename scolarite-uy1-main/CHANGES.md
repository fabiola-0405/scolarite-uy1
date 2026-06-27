**Pourquoi ?** Le cahier des charges du TP 9 exige un export CSV
des résultats par UE.

---

### 5. `UEDAOImpl.java`
**Amélioration : Gestion des doublons de code UE**

Même logique que pour les étudiants — détection propre des doublons
de code UE dans `inserer()` et `mettreAJour()`.

---

### 6. `ReferenceDAOImpl.java`
**Amélioration : Gestion des doublons de filière et d'année**

Ajout de la détection des doublons dans :
- `insererFiliere()` et `mettreAJourFiliere()`
- `insererAnnee()` et `mettreAJourAnnee()`

---

## ✅ Points techniques maîtrisés

- **Pattern Singleton** avec `synchronized` pour la connexion MySQL
- **PreparedStatement** partout → protection contre les injections SQL
- **try-with-resources** → fermeture automatique des flux JDBC
- **Statistiques SQL** avec `COUNT`, `AVG`, `MAX`, `MIN` calculées
  directement en base de données
- **DAOException** personnalisée avec `isDuplicateKey()` (code 1062)
- **Clé étrangère** (code 1451) gérée dans les suppressions

---

## 🗄️ Structure de la base de données

```sql
annees_academiques (id, libelle)
filieres           (id, code, intitule)
etudiants          (id, matricule, nom, prenom, filiere_id, niveau, date_naissance)
unites_enseignement(id, code, intitule, credits, filiere_id, niveau, semestre)
notes              (id, etudiant_id, ue_id, annee_id, note_cc, note_examen, 
                    moyenne, mention, statut, session)
```

---

## ▶️ Comment exécuter le projet

### Prérequis
- Java 17+
- MySQL 8.0
- Maven 3.8+

### Configuration
```bash
cp src/main/resources/config.properties.example \
   src/main/resources/config.properties
# Modifier db.user et db.password selon votre installation
```

### Base de données
```sql
CREATE DATABASE scolarite_uy1;
source src/main/resources/db/schema.sql
source src/main/resources/db/seed.sql
```

### Lancement
```bash
mvn clean compile exec:java
```
Ou via IntelliJ : clic droit sur `Main.java` → **Run 'Main'**