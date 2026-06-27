# Base de données — Scolarité UY1

## Mise en route (Docker)

Le `docker-compose.yml` à la racine lance un MySQL 8 qui charge automatiquement, au premier
démarrage, `schema.sql` puis `seed.sql` (montés dans `/docker-entrypoint-initdb.d/`).

```bash
docker compose up -d            # démarre MySQL + initialise schéma & données
docker compose down -v          # supprime tout (volume inclus) pour repartir à zéro
```

`schema.sql` est la **source unique de vérité** : le même fichier sert au conteneur et à un
import manuel (`mysql -u root -p < schema.sql`).

## Schéma relationnel

```
annees_academiques ──┐
                     │
filieres ──< etudiants ──< notes >── unites_enseignement >── filieres
                     └──────────────────┘
                          (notes référence aussi annee_id)
```

Relations :
- `etudiants.filiere_id` → `filieres.id`
- `unites_enseignement.filiere_id` → `filieres.id`
- `notes.etudiant_id` → `etudiants.id`
- `notes.ue_id` → `unites_enseignement.id`
- `notes.annee_id` → `annees_academiques.id`

> **Note de modélisation.** La table `semestres` n'existe pas : le semestre (1 ou 2) est un
> attribut de l'UE, indépendant de l'année. L'année académique d'une note est portée
> directement par `notes.annee_id`. Cela permet de réutiliser une même UE (`ICT308`) sur
> plusieurs années sans la dupliquer.

## Tables

### `annees_academiques`
| Colonne | Type | Contrainte |
|---|---|---|
| id | INT | PK AUTO_INCREMENT |
| libelle | VARCHAR(20) | NOT NULL UNIQUE — ex: "2025-2026" |

### `filieres`
| Colonne | Type | Contrainte |
|---|---|---|
| id | INT | PK AUTO_INCREMENT |
| code | VARCHAR(10) | NOT NULL UNIQUE — ex: "ICT" |
| intitule | VARCHAR(100) | NOT NULL |

La filière est un **programme pur** (ICT, GEL, GCI). Elle ne porte plus le niveau : un même
programme accueille des étudiants de L1 à M2.

### `etudiants`
| Colonne | Type | Contrainte |
|---|---|---|
| id | INT | PK AUTO_INCREMENT |
| matricule | VARCHAR(20) | NOT NULL UNIQUE |
| nom | VARCHAR(50) | NOT NULL |
| prenom | VARCHAR(100) | NOT NULL |
| filiere_id | INT | FK → filieres |
| niveau | VARCHAR(5) | L1 / L2 / L3 / M1 / M2 — niveau **courant** de l'étudiant |
| date_naissance | DATE | nullable |

> `niveau` représente le niveau courant. L'historique de progression (L1→M2 au fil des ans)
> n'est pas modélisé : hors périmètre du TP. Les notes restent rattachées à leur année via
> `notes.annee_id`.

### `unites_enseignement`
| Colonne | Type | Contrainte |
|---|---|---|
| id | INT | PK AUTO_INCREMENT |
| code | VARCHAR(15) | NOT NULL UNIQUE — ex: "ICT308" |
| intitule | VARCHAR(150) | NOT NULL |
| credits | TINYINT | DEFAULT 3 |
| filiere_id | INT | FK → filieres |
| niveau | VARCHAR(5) | L1 / L2 / L3 / M1 / M2 — niveau auquel l'UE est enseignée |
| semestre | TINYINT | 1 ou 2 (année-agnostique) |

L'UE porte `filiere_id` + `niveau` : on peut ainsi proposer dans la saisie uniquement les UEs
correspondant à la filière et au niveau de l'étudiant.

### `notes`
| Colonne | Type | Contrainte |
|---|---|---|
| id | INT | PK AUTO_INCREMENT |
| etudiant_id | INT | FK → etudiants (CASCADE DELETE) |
| ue_id | INT | FK → unites_enseignement |
| annee_id | INT | FK → annees_academiques |
| note_cc | DECIMAL(4,2) | nullable, CHECK [0,20] |
| note_examen | DECIMAL(4,2) | nullable, CHECK [0,20] |
| moyenne | DECIMAL(4,2) | calculé par l'application |
| mention | VARCHAR(20) | TB / B / AB / Passable / Insuffisant |
| statut | VARCHAR(15) | ADMIS / RATTRAPAGE / AJOURNE / EN_ATTENTE |
| session | VARCHAR(20) | SESSION_NORMALE / SESSION_RATTRAPAGE |
| date_saisie | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE |

Contrainte unique : `(etudiant_id, ue_id, annee_id, session)` — une note par étudiant, par UE,
par année, par session.

> **Levée de collision de nommage.** `statut = RATTRAPAGE` est un *résultat* de l'étudiant
> (moyenne entre 7 et 10). `session = SESSION_RATTRAPAGE` est l'*épreuve* de seconde chance.
> Les valeurs de `session` sont préfixées `SESSION_` pour qu'aucune confusion ne soit possible.

---

## Script de création complet

```sql
CREATE DATABASE IF NOT EXISTS scolarite_uy1
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE scolarite_uy1;

CREATE TABLE annees_academiques (
    id      INT PRIMARY KEY AUTO_INCREMENT,
    libelle VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE filieres (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    code     VARCHAR(10)  NOT NULL UNIQUE,
    intitule VARCHAR(100) NOT NULL
);

CREATE TABLE etudiants (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    matricule      VARCHAR(20)  NOT NULL UNIQUE,
    nom            VARCHAR(50)  NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    filiere_id     INT NOT NULL,
    niveau         VARCHAR(5)   NOT NULL,
    date_naissance DATE,
    FOREIGN KEY (filiere_id) REFERENCES filieres(id)
);

CREATE TABLE unites_enseignement (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    code       VARCHAR(15)  NOT NULL UNIQUE,
    intitule   VARCHAR(150) NOT NULL,
    credits    TINYINT      NOT NULL DEFAULT 3,
    filiere_id INT          NOT NULL,
    niveau     VARCHAR(5)   NOT NULL,
    semestre   TINYINT      NOT NULL,
    CONSTRAINT chk_semestre CHECK (semestre IN (1, 2)),
    FOREIGN KEY (filiere_id) REFERENCES filieres(id)
);

CREATE TABLE notes (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    etudiant_id  INT           NOT NULL,
    ue_id        INT           NOT NULL,
    annee_id     INT           NOT NULL,
    note_cc      DECIMAL(4,2),
    note_examen  DECIMAL(4,2),
    moyenne      DECIMAL(4,2),
    mention      VARCHAR(20),
    statut       VARCHAR(15),
    session      VARCHAR(20)   NOT NULL DEFAULT 'SESSION_NORMALE',
    date_saisie  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
                               ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_note (etudiant_id, ue_id, annee_id, session),
    CONSTRAINT chk_cc     CHECK (note_cc     IS NULL OR note_cc     BETWEEN 0 AND 20),
    CONSTRAINT chk_examen CHECK (note_examen IS NULL OR note_examen BETWEEN 0 AND 20),
    FOREIGN KEY (etudiant_id) REFERENCES etudiants(id)        ON DELETE CASCADE,
    FOREIGN KEY (ue_id)       REFERENCES unites_enseignement(id),
    FOREIGN KEY (annee_id)    REFERENCES annees_academiques(id)
);
```

---

## Données initiales (seed)

```sql
-- Année académique
INSERT INTO annees_academiques (libelle) VALUES ('2025-2026');

-- Filières (programmes purs, sans niveau)
INSERT INTO filieres (code, intitule) VALUES
    ('ICT', 'Informatique & Télécommunications'),
    ('GEL', 'Génie Électrique'),
    ('GCI', 'Génie Civil');

-- UE exemple (filière ICT, niveau L3, semestre 2)
INSERT INTO unites_enseignement (code, intitule, credits, filiere_id, niveau, semestre) VALUES
    ('ICT308', 'Technologies Internet',       3, 1, 'L3', 2),
    ('ICT310', 'Bases de données avancées',   3, 1, 'L3', 2),
    ('ICT312', 'Systèmes distribués',         3, 1, 'L3', 2);

-- Étudiants exemple (filière ICT, niveau L3)
INSERT INTO etudiants (matricule, nom, prenom, filiere_id, niveau, date_naissance) VALUES
    ('19B0001', 'MBARGA', 'Alain',  1, 'L3', '2003-04-12'),
    ('19B0002', 'OWONA',  'Pierre', 1, 'L3', '2002-11-30'),
    ('19B0003', 'NKODO',  'Sophie', 1, 'L3', '2003-07-08');
```

---

## Requête statistiques (utilisée par NoteDAOImpl)

```sql
SELECT
    COUNT(*)                                    AS total,
    SUM(CASE WHEN statut = 'ADMIS'      THEN 1 ELSE 0 END) AS nb_admis,
    SUM(CASE WHEN statut = 'RATTRAPAGE' THEN 1 ELSE 0 END) AS nb_rattrapage,
    SUM(CASE WHEN statut = 'AJOURNE'    THEN 1 ELSE 0 END) AS nb_ajourne,
    ROUND(AVG(moyenne), 2)                      AS moyenne_generale,
    MAX(moyenne)                                AS note_max,
    MIN(moyenne)                                AS note_min
FROM notes
WHERE ue_id    = ?
  AND annee_id = ?
  AND session  = ?
  AND moyenne IS NOT NULL;
```
