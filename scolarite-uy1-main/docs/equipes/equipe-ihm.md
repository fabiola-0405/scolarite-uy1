# Équipe IHM Swing

**Membres :** 3 étudiants  
**Périmètre :** `ui/` entier (panels, dialogs, components, theme)

## Responsabilités

Concevoir une interface graphique soignée et ergonomique.  
L'UI ne touche jamais JDBC — toutes les données passent par le `service/`.

**Contrat envers les autres équipes :**
- L'équipe IHM attend `NoteService` + `ValidationUtil` (Core & Métier) avant `NoteDialog`
- L'équipe IHM attend les implémentations DAO (Persistance) pour brancher les workers
- L'équipe IHM fournit à l'équipe Multithreading les points d'injection des SwingWorkers

---

## Fichiers assignés

| Fichier | Membre |
|---|---|
| `theme/AppTheme.java` | Membre 6 |
| `theme/ColorPalette.java` | Membre 6 |
| `MainFrame.java` | Membre 6 |
| `components/SidebarNav.java` | Membre 6 |
| `components/RoundedPanel.java` | Membre 6 |
| `panels/DashboardPanel.java` | Membre 7 |
| `panels/StatistiquesPanel.java` | Membre 7 |
| `components/StatCard.java` | Membre 7 |
| `panels/NotesPanel.java` | Membre 8 |
| `dialogs/NoteDialog.java` | Membre 8 |
| `components/NoteTableModel.java` | Membre 8 |
| `components/StatutCellRenderer.java` | Membre 8 |
| `components/MentionCellRenderer.java` | Membre 8 |
| `panels/EtudiantsPanel.java` | Membres 6 + 8 |
| `dialogs/EtudiantDialog.java` | Membre 6 |
| `panels/UEPanel.java` | Membre 6 |
| `dialogs/UEDialog.java` | Membre 6 |
| `components/EtudiantTableModel.java` | Membre 8 |

---

## Palette de couleurs

```java
// ColorPalette.java — source unique de vérité pour toutes les couleurs
PRIMARY      #1565C0   bleu UY1 — boutons primaires, icônes actives
SIDEBAR_BG   #0D47A1   fond sidebar
ACCENT       #42A5F5   hover, focus, bordures actives
ADMIS        #27AE60   badge vert
RATTRAPAGE   #F39C12   badge orange
AJOURNE      #E74C3C   badge rouge
EN_ATTENTE   #95A5A6   badge gris (note non saisie)
BG_CARD      #FFFFFF   fond des cartes (mode clair)
TEXT_PRIMARY #1A1A2E   texte principal
TEXT_MUTED   #6B7280   texte secondaire
```

---

## Structure MainFrame

```
JFrame (MainFrame)
└── JPanel (BorderLayout)
    ├── NORTH  → JPanel header (logo + titre + horloge + toggle dark)
    ├── WEST   → SidebarNav (220px fixe, fond SIDEBAR_BG)
    └── CENTER → JPanel (CardLayout)
                  ├── "dashboard"    → DashboardPanel
                  ├── "etudiants"    → EtudiantsPanel
                  ├── "notes"        → NotesPanel
                  ├── "ue"           → UEPanel
                  └── "statistiques" → StatistiquesPanel
```

### SidebarNav — boutons de navigation

Chaque item = `JButton` personnalisé, fond transparent, texte blanc.  
À la sélection : fond `ACCENT` avec opacité 20%, texte `PRIMARY`, icône colorée.  
La navigation appelle `CardLayout.show()` sur le panneau central.

---

## Maquettes des panneaux principaux

### DashboardPanel

```
┌────────────────────────────────────────────────────────────────┐
│  Tableau de bord  —  Année 2025-2026                          │
├──────────┬──────────┬──────────┬──────────────────────────────┤
│  234     │  87.3%   │  11.4    │   32                        │
│ Étudiants│ Taux adm.│ Moy. gén.│ Rattrapage                  │
│ inscrits │          │          │                             │
├──────────┴──────────┴──────────┴──────────────────────────────┤
│                                                               │
│  ┌─ Répartition (dessin manuel) ─┐  ┌─ Top 5 moyennes ──────┐│
│  │                               │  │ 1. MBARGA A.   18.0  ││
│  │   ████ Admis   87%            │  │ 2. OWONA P.    17.5  ││
│  │   ▓▓   Rattrap  9%            │  │ 3. NKODO S.    17.0  ││
│  │   ░    Ajourné  4%            │  │ 4. BIYA M.     16.8  ││
│  │                               │  │ 5. ATEBA R.    16.5  ││
│  └───────────────────────────────┘  └──────────────────────┘│
└────────────────────────────────────────────────────────────────┘
```

Les 4 `StatCard` = `RoundedPanel` avec ombre, chiffre 32pt bold, libellé 11pt `TEXT_MUTED`.  
Le graphique circulaire est dessiné via `paintComponent()` + `Graphics2D.fillArc()` — pas de bibliothèque externe.

### NotesPanel

```
┌─────────────────────────────────────────────────────────────────┐
│ Année : [2025-2026 ▼]  UE : [ICT308 — Technologies Internet ▼] │
│ Session : (●) Normale  ( ) Rattrapage      [＋ Ajouter]  [⬇CSV]│
├────────────────────────────────── Recherche: [______________] ──┤
│ Matricule  │ Nom & Prénom     │ CC    │ Exam  │  Moy  │ Statut  │
├────────────┼──────────────────┼───────┼───────┼───────┼─────────┤
│ 19B0001    │ MBARGA Alain     │ 14.50 │ 16.00 │ 15.40 │[ADMIS]  │
│ 19B0002    │ OWONA Pierre     │  8.00 │  6.50 │  6.95 │[AJOURNÉ]│
│ 19B0003    │ NKODO Sophie     │ 12.00 │  9.00 │  9.90 │[RATTR.] │
│ 19B0004    │ BIYA Marc        │   —   │   —   │   —   │  [—]    │
├────────────────────────────────────────────────────────────────-┤
│ Total: 129 │ Admis: 85 │ Rattrapage: 32 │ Ajourné: 12          │
│ Moyenne générale : 11.3 / 20                                    │
└─────────────────────────────────────────────────────────────────┘
```

- Sélecteurs Année (`JComboBox<AnneeAcademique>`) + UE (`JComboBox<UniteEnseignement>`) — le rechargement des notes dépend du triplet (UE, année, session)
- Boutons radio Session = `Session.SESSION_NORMALE` / `Session.SESSION_RATTRAPAGE`
- Recherche = filtre en temps réel sur `NoteTableModel` (pas de requête DB à chaque frappe)
- Double-clic sur ligne = ouvre `NoteDialog` pré-rempli
- Barre de statut en bas = panel fixe mis à jour après chaque rechargement

### NoteDialog

```
┌──────────────────────────────────────┐
│  Saisie des notes — MBARGA Alain     │
│  UE : ICT308 · Session : Normale     │
│  ────────────────────────────────    │
│  Note CC    [ 14.50 ]  /20           │
│  Note Examen[ 16.00 ]  /20           │
│  ────────────────────────────────    │
│  Moyenne calculée :     15.40 / 20   │
│  Mention :              Bien         │
│  Statut :             ● ADMIS        │
│                                      │
│  ← mise à jour à chaque frappe       │
│                                      │
│          [Annuler]   [Enregistrer]   │
└──────────────────────────────────────┘
```

`DocumentListener` sur les deux champs → appel `NoteService.traiterNote()` → mise à jour labels.  
Le bouton Enregistrer est désactivé si la validation échoue.

---

## Composants réutilisables

### `RoundedPanel`

`JPanel` avec `paintComponent()` surchargé : coins arrondis (radius=12) + ombre portée légère.  
`setOpaque(false)` obligatoire sur le parent pour que l'ombre soit visible.

### `StatCard`

Étend `RoundedPanel`. Constructeur : `StatCard(String valeur, String libelle, Color couleurAccent)`.  
Valeur en `Font(36, BOLD)`, libellé en `Font(11, PLAIN)` couleur `TEXT_MUTED`.

### `StatutCellRenderer`

Étend `DefaultTableCellRenderer`.  
Retourne un `JLabel` avec fond `Statut.getCouleurHex()`, texte blanc bold, bords arrondis simulés par padding.

### `NoteTableModel`

Étend `AbstractTableModel`. Colonnes : Matricule, Nom & Prénom, CC, Examen, Moyenne, Statut, Mention.  
`getColumnClass(int)` retourne `Double.class` pour les colonnes numériques (tri automatique correct).  
`isCellEditable()` retourne `false` — édition uniquement via `NoteDialog`.

---

## Règles de codage UI

1. **Jamais de JDBC dans l'UI** — passer par `service.*` uniquement
2. **Jamais de `new Thread()` dans un panel** — les workers sont dans `ui/workers/` (injectés par `MainFrame`)
3. **`GridBagLayout`** pour les formulaires (`EtudiantDialog`, `NoteDialog`, `UEDialog`)
4. **`BorderLayout`** pour la structure générale de chaque panneau
5. Toutes les chaînes visibles en **français**
6. Messages d'erreur via `JOptionPane.showMessageDialog()` avec `JOptionPane.ERROR_MESSAGE`
