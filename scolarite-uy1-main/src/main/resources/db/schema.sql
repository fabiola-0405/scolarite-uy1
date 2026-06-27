-- =====================================================================
-- Scolarité UY1 — Schéma de base de données
-- Source unique de vérité. Utilisé par :
--   - le conteneur MySQL (monté dans /docker-entrypoint-initdb.d/)
--   - l'import manuel : mysql -u root -p < schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS scolarite_uy1
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE scolarite_uy1;

-- Interprète le flux SQL en UTF-8 (évite le double-encodage des accents au chargement).
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- Années académiques
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS annees_academiques (
    id      INT PRIMARY KEY AUTO_INCREMENT,
    libelle VARCHAR(20) NOT NULL UNIQUE          -- "2025-2026"
);

-- ---------------------------------------------------------------------
-- Filières (programme pur — sans niveau)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS filieres (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    code     VARCHAR(10)  NOT NULL UNIQUE,        -- "ICT"
    intitule VARCHAR(100) NOT NULL
);

-- ---------------------------------------------------------------------
-- Étudiants (niveau courant porté ici)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS etudiants (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    matricule      VARCHAR(20)  NOT NULL UNIQUE,
    nom            VARCHAR(50)  NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    filiere_id     INT          NOT NULL,
    niveau         VARCHAR(5)   NOT NULL,         -- L1 / L2 / L3 / M1 / M2
    date_naissance DATE,
    FOREIGN KEY (filiere_id) REFERENCES filieres(id)
);

-- ---------------------------------------------------------------------
-- Unités d'enseignement (semestre = attribut 1/2, année-agnostique)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS unites_enseignement (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    code       VARCHAR(15)  NOT NULL UNIQUE,      -- "ICT308"
    intitule   VARCHAR(150) NOT NULL,
    credits    TINYINT      NOT NULL DEFAULT 3,
    filiere_id INT          NOT NULL,
    niveau     VARCHAR(5)   NOT NULL,             -- niveau d'enseignement
    semestre   TINYINT      NOT NULL,             -- 1 ou 2
    CONSTRAINT chk_semestre CHECK (semestre IN (1, 2)),
    FOREIGN KEY (filiere_id) REFERENCES filieres(id)
);

-- ---------------------------------------------------------------------
-- Notes (porte annee_id + session)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notes (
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
    FOREIGN KEY (etudiant_id) REFERENCES etudiants(id)         ON DELETE CASCADE,
    FOREIGN KEY (ue_id)       REFERENCES unites_enseignement(id),
    FOREIGN KEY (annee_id)    REFERENCES annees_academiques(id)
);
