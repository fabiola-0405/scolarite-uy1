# Scolarité UY1 — Gestion des Notes d'Examen

Application Java/Swing de gestion des notes de CC et d'Examen pour l'Université de Yaoundé I.  
Projet réalisé dans le cadre du cours ICT308 — Programmation Orientée Objet Avancée.

## Fonctionnalités

- Gestion des étudiants (CRUD complet, recherche)
- Gestion des Unités d'Enseignement par semestre et année académique (CRUD, recherche)
- Gestion du référentiel : filières et années académiques (CRUD complet)
- Saisie des notes CC et Examen avec calcul automatique (CC 30% + Exam 70%)
- Calcul des mentions (TB / B / AB / Passable / Insuffisant) et statuts (Admis / Rattrapage / Ajourné)
- Tableau de bord statistique (taux d'admission, moyenne générale, répartition en anneau)
- Export CSV des résultats par UE
- Interface « Material / Google » (FlatLaf) avec thème clair/sombre

## Prérequis

- Java 17+
- Maven 3.8+
- Docker + Docker Compose *(recommandé)* — **ou** un MySQL 8.0+ local

## Configuration de la base de données

### Option A — Docker (recommandé, reproductible)

Lance un MySQL 8 préconfiguré qui charge automatiquement le schéma **et** les données de
démonstration au premier démarrage :

```bash
docker compose up -d
```

Le conteneur écoute sur `localhost:3307` (port hôte choisi pour éviter tout conflit avec un
MySQL déjà installé sur 3306). Identifiants par défaut (déjà alignés sur
`config.properties.example`) : utilisateur `scolarite`, mot de passe `scolarite`, base
`scolarite_uy1`.

Pour repartir d'une base vierge (réinitialise les données) :

```bash
docker compose down -v && docker compose up -d
```

### Option B — MySQL local existant

```bash
mysql -u root -p < src/main/resources/db/schema.sql
mysql -u root -p < src/main/resources/db/seed.sql   # données de démo (optionnel)
```

### Fichier de configuration

```bash
cp src/main/resources/config.properties.example src/main/resources/config.properties
```

Les valeurs par défaut conviennent au conteneur Docker. Pour un MySQL local, adaptez
`db.user` / `db.password` dans `src/main/resources/config.properties`.

## Compilation et lancement

```bash
# Compiler et packager
mvn clean package -q

# Lancer l'application
java -jar target/scolarite-uy1-1.0.0.jar
```

Ou directement depuis un IDE (IntelliJ / Eclipse) en lançant `Main.java`.

## Tests

Les tests unitaires (logique métier, validation, export) s'exécutent sans dépendance externe.
Les tests d'intégration (`*IT`) vérifient les DAO contre une base MySQL de test.

Préparer la base de test une seule fois (conteneur `docker compose` démarré) :

```bash
docker exec scolarite-mysql mysql -uroot -proot \
  -e "CREATE DATABASE IF NOT EXISTS scolarite_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
      GRANT ALL PRIVILEGES ON scolarite_test.* TO 'scolarite'@'%'; FLUSH PRIVILEGES;"
```

Puis lancer toute la suite (le schéma est appliqué automatiquement à la base de test) :

```bash
mvn test
```

## Structure du projet

```
src/main/java/cm/uy1/scolarite/
├── model/        — Entités métier (Etudiant, Note, UE, enums)
├── dao/          — Interfaces DAO + implémentations JDBC
├── service/      — Logique métier (calculs, statistiques)
├── ui/           — Interface graphique Swing
└── util/         — Validation, export CSV
```

Voir `docs/architecture.md` pour le détail des couches.

## Équipe

| # | Nom | Équipe |
|---|-----|--------|
| 1 | Membre 1 | Core & Métier |
| 2 | Membre 2 | Core & Métier |
| 3 | Membre 3 | Core & Métier |
| 4 | Membre 4 | Persistance & Données |
| 5 | Membre 5 | Persistance & Données |
| 6 | Membre 6 | IHM Swing |
| 7 | Membre 7 | IHM Swing |
| 8 | Membre 8 | IHM Swing |
| 9 | Membre 9 | Performance & Multithreading |
| 10 | Membre 10 | Performance & Multithreading |

## Barème évaluation

| Critère | Points |
|---|---|
| Architecture & Qualité POO | /4 |
| Interface Graphique Swing | /4 |
| Mécanique Multithreading | /3 |
| Persistance des Données | /3 |
| Robustesse (Exceptions) | /2 |
| Soutenance & Maîtrise Individuelle | /4 |
| **Total** | **/20** |
