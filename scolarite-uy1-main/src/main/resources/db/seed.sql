-- =====================================================================
-- Scolarité UY1 — Données de démonstration
-- Exécuté après schema.sql (ordre alphabétique des scripts d'init Docker).
-- =====================================================================

USE scolarite_uy1;

-- Force l'interprétation UTF-8 du flux : sans cela, le client mysql par défaut
-- (latin1) double-encode les accents au chargement (« Génie » → « GÃ©nie »).
SET NAMES utf8mb4;

-- Année académique
INSERT INTO annees_academiques (libelle) VALUES ('2025-2026');

-- Filières (programmes purs)
INSERT INTO filieres (code, intitule) VALUES
    ('ICT', 'Informatique & Télécommunications'),
    ('GEL', 'Génie Électrique'),
    ('GCI', 'Génie Civil');

-- UE (filière ICT = id 1, niveau L3, semestre 2)
INSERT INTO unites_enseignement (code, intitule, credits, filiere_id, niveau, semestre) VALUES
    ('ICT308', 'Technologies Internet',     3, 1, 'L3', 2),
    ('ICT310', 'Bases de données avancées', 3, 1, 'L3', 2),
    ('ICT312', 'Systèmes distribués',       3, 1, 'L3', 2);

-- Étudiants (filière ICT, niveau L3)
INSERT INTO etudiants (matricule, nom, prenom, filiere_id, niveau, date_naissance) VALUES
    ('19B0001', 'MBARGA', 'Alain',     1, 'L3', '2003-04-12'),
    ('19B0002', 'OWONA',  'Pierre',    1, 'L3', '2002-11-30'),
    ('19B0003', 'NKODO',  'Sophie',    1, 'L3', '2003-07-08'),
    ('19B0004', 'BIYA',   'Marc',      1, 'L3', '2003-01-22'),
    ('19B0005', 'ATEBA',  'Rachel',    1, 'L3', '2002-09-15');

-- Notes ICT308 (ue_id 1), année 2025-2026 (annee_id 1), session normale.
-- moyenne = CC*0,30 + Examen*0,70 ; statut (≥10 Admis / [7,10[ Rattrapage / <7 Ajourné)
-- et mention pré-calculés pour rester cohérents (l'application ne recalcule qu'à l'édition).
-- L'étudiant 4 n'a pas encore de notes → champs calculés NULL (statut « en attente »).
INSERT INTO notes
    (etudiant_id, ue_id, annee_id, note_cc, note_examen, moyenne, statut, mention, session) VALUES
    (1, 1, 1, 14.50, 16.00, 15.55, 'ADMIS',      'BIEN',        'SESSION_NORMALE'),
    (2, 1, 1,  8.00,  6.50,  6.95, 'AJOURNE',    'INSUFFISANT', 'SESSION_NORMALE'),
    (3, 1, 1, 12.00,  9.00,  9.90, 'RATTRAPAGE', 'INSUFFISANT', 'SESSION_NORMALE'),
    (4, 1, 1, NULL,   NULL,  NULL,  NULL,         NULL,         'SESSION_NORMALE');
