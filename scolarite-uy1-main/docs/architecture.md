# Architecture — Scolarité UY1

## Vue d'ensemble

L'application suit une architecture **MVC Layered** en 4 couches strictement séparées.  
Règle absolue : une couche ne peut importer que la couche immédiatement en dessous.

```
┌─────────────────────────────────────────────────────────┐
│  UI  (cm.uy1.scolarite.ui)                              │
│  MainFrame · panels · dialogs · components · workers   │
│  → importe uniquement : service.*  et  model.*          │
├─────────────────────────────────────────────────────────┤
│  Service  (cm.uy1.scolarite.service)                    │
│  NoteService · StatistiquesService                      │
│  → importe uniquement : dao.*  et  model.*              │
├─────────────────────────────────────────────────────────┤
│  DAO  (cm.uy1.scolarite.dao)                            │
│  Interfaces + implémentations JDBC + DatabaseConnection │
│  → importe uniquement : model.*  et  java.sql           │
├─────────────────────────────────────────────────────────┤
│  Model  (cm.uy1.scolarite.model)                        │
│  POJO purs — aucune dépendance externe                  │
└─────────────────────────────────────────────────────────┘
```

**Interdictions explicites :**
- L'UI n'importe **jamais** `dao.*` ni `java.sql.*`
- Le Service n'importe **jamais** `javax.swing.*`
- Les DAO ne contiennent **aucune logique métier** (pas de calcul de moyenne)

---

## Couche Model

Classes POJO avec getters/setters. Aucune dépendance vers JDBC ou Swing.

| Classe | Rôle |
|---|---|
| `Etudiant` | Identité d'un étudiant (matricule, nom, prénom, filière, **niveau**) |
| `UniteEnseignement` | UE avec code, intitulé, crédits, filière, niveau, semestre (1 ou 2) |
| `Note` | Notes CC + Examen d'un étudiant pour une UE et une année + champs calculés |
| `AnneeAcademique` | Libellé type "2025-2026" — porté par la `Note` |
| `Filiere` | Programme pur : code + intitulé (ICT, GEL…) — **sans niveau** |
| `Niveau` *(enum)* | L1 / L2 / L3 / M1 / M2 |
| `Statut` *(enum)* | ADMIS / RATTRAPAGE / AJOURNÉ / EN_ATTENTE — avec couleur hex |
| `Mention` *(enum)* | TRES\_BIEN / BIEN / ASSEZ\_BIEN / PASSABLE / INSUFFISANT |

> Pas de classe `Semestre` : le semestre (1 ou 2) est un simple attribut `int` de l'UE,
> année-agnostique. Le niveau (`Niveau`) appartient à l'`Etudiant` et à l'`UniteEnseignement`,
> jamais à la `Filiere`.

---

## Couche DAO

Pattern **Interface + Implémentation**.

| Interface | Implémentation | Responsabilité |
|---|---|---|
| `IEtudiantDAO` | `EtudiantDAOImpl` | CRUD étudiants + recherche |
| `INoteDAO` | `NoteDAOImpl` | CRUD notes + statistiques SQL |
| `IUEDAO` | `UEDAOImpl` | CRUD unités d'enseignement |
| `IReferenceDAO` | `ReferenceDAOImpl` | Lecture filières + années académiques (alimente les combos) |

`DatabaseConnection` : Singleton gérant la connexion MySQL unique.  
`DAOException` : exception vérifiée wrappant `SQLException` — expose `isDuplicateKey()`.

Toutes les requêtes utilisent **`PreparedStatement`** — aucune concaténation de chaîne SQL.

---

## Couche Service

Logique métier pure, testable indépendamment de la DB et de l'UI.

| Classe | Méthodes clés |
|---|---|
| `NoteService` | `calculerMoyenne()`, `determinerStatut()`, `determinerMention()`, `traiterNote()` |
| `StatistiquesService` | `calculer(ueId, session)` → délègue `COUNT`/`AVG` au DAO |

**Formule de pondération :** `moyenne = (noteCC × 0.30) + (noteExamen × 0.70)`

**Seuils statut :**
- ≥ 10.0 → ADMIS
- [7.0, 10.0) → RATTRAPAGE
- < 7.0 → AJOURNÉ

**Seuils mention :**
- ≥ 16 → Très Bien | ≥ 14 → Bien | ≥ 12 → Assez Bien | ≥ 10 → Passable | < 10 → Insuffisant

---

## Couche UI

Structure **BorderLayout** globale : sidebar fixe à gauche (220 px), zone centrale en `CardLayout`.

```
MainFrame (BorderLayout)
├── WEST  → SidebarNav (navigation par panneaux)
└── CENTER → CardLayout
              ├── DashboardPanel    (statistiques globales + Top 5)
              ├── EtudiantsPanel    (JTable + CRUD étudiants)
              ├── NotesPanel        (saisie notes par UE + export CSV)
              ├── UEPanel           (gestion des UE par semestre)
              └── StatistiquesPanel (détail stats par UE)
```

### Règles UI

- Toutes les opérations DB se font dans un **SwingWorker** (jamais sur l'EDT)
- Les mises à jour visuelles se font via `SwingUtilities.invokeLater()`
- Un thread daemon (`setDaemon(true)`) affiche l'horloge en temps réel dans la barre de titre
- Les validations de saisie utilisent `ValidationUtil` avant tout appel au service

---

## Flux de données — saisie d'une note

```
[NoteDialog] 
    → saisie CC + Examen
    → DocumentListener → NoteService.traiterNote()  (recalcul live)
    → [Enregistrer] → ValidationUtil.validerNote()
    → NoteService.traiterNote()
    → INoteDAO.inserer() ou mettreAJour()  (via PreparedStatement)
    → NoteLoader (SwingWorker) recharge la JTable
    → NoteTableModel.fireTableDataChanged()
```

---

## Gestion des erreurs

| Source | Type | Traitement |
|---|---|---|
| Saisie invalide (note hors [0,20]) | `IllegalArgumentException` | Dialog JOptionPane.ERROR dans le panel |
| Erreur JDBC | `DAOException` | Message utilisateur + log console |
| Doublon (matricule ou note existante) | `DAOException.isDuplicateKey()` | Message spécifique "déjà enregistré" |
| Connexion DB perdue | `DAOException` | Tentative reconnexion auto dans `DatabaseConnection` |
