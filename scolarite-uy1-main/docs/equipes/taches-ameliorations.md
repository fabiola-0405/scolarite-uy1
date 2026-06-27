# Backlog d'améliorations — par équipe

Tâches d'amélioration et d'ajout réparties sur les 4 équipes, à partir de l'état
actuel du code. Chaque tâche indique une **priorité**, les **fichiers concernés** et
un **critère d'acceptation** (« fait quand… »).

**Priorités :** `P0` = bug / risque réel à corriger en premier · `P1` = amélioration
importante · `P2` = confort / bonus.

## Règles de travail communes

- Une branche par tâche : `feat/<equipe>-<sujet>` ou `fix/<equipe>-<sujet>`.
- Jamais de `git push --force` sur `main`. Passer par une Pull Request.
- Respecter l'architecture en couches (voir `docs/architecture.md`) :
  UI → Service → DAO → Model. L'UI n'importe jamais `dao.*` ni `java.sql.*`.
- Toute nouvelle logique métier doit avoir un test unitaire (`src/test/...`).
- `mvn test` doit rester vert avant toute PR.
- Toute requête SQL passe par `PreparedStatement`.

## Dépendances entre équipes (à coordonner)

- **Le point le plus urgent (P0)** touche 2 équipes : la connexion JDBC est
  **partagée et unique** (`DatabaseConnection`) alors que plusieurs `SwingWorker`
  l'utilisent en parallèle. Une `java.sql.Connection` n'est pas conçue pour un usage
  concurrent → résultats corrompus / exceptions aléatoires possibles.
  → **Persistance & Performance** doivent traiter ça ensemble (pool de connexions).
- Core fournit les contrats (`Service`, `ValidationUtil`) consommés par l'IHM.
- Persistance fournit les DAO consommés par les Services et les workers.

---

# Équipe Core & Métier
`model/` · `service/` · `util/ValidationUtil.java`

| # | P | Tâche | Fichiers | Fait quand… |
|---|---|-------|----------|-------------|
| C1 | P0 | **Invariant de calcul sur la Note.** Aujourd'hui la moyenne/statut/mention ne sont calculés qu'à l'édition (`NoteDialog`). Une note insérée avec CC+Examen mais sans champs calculés s'affiche « 0.00 / — ». Ajouter `Note.estCoherente()` et garantir que `NoteService.traiterNote()` est la seule porte d'entrée. | `model/Note.java`, `service/NoteService.java` | Impossible d'avoir une note avec CC+Examen renseignés et moyenne nulle ; test unitaire le prouve. |
| C2 | P1 | **Validation du matricule par expression régulière** (format réel UY1, ex. `^\d{2}[A-Z]\d{4}$`) au lieu d'un simple contrôle de longueur. | `util/ValidationUtil.java` | Un matricule mal formé est refusé avec un message clair ; tests des cas limites. |
| C3 | P1 | **Validation de la date de naissance** : pas dans le futur, âge plausible (ex. 15–80 ans). | `util/ValidationUtil.java`, `ui/dialogs/EtudiantDialog.java` (appel) | Une date future ou aberrante est rejetée. |
| C4 | P1 | **Moyenne semestrielle pondérée par les crédits** (nouveau calcul métier) : moyenne d'un étudiant sur toutes ses UE d'un semestre = Σ(moyenne×crédits)/Σcrédits. | `service/NoteService.java` (ou nouveau `BulletinService`), `model/UniteEnseignement.java` | Méthode testée ; base d'un futur bulletin. |
| C5 | P1 | **Gestion de la session de rattrapage** : règle métier reliant `SESSION_NORMALE` et `SESSION_RATTRAPAGE` (le statut final dépend des deux). | `service/NoteService.java`, `model/Session.java` | Le statut « après rattrapage » est calculé et testé. |
| C6 | P2 | **Couverture de tests des seuils exacts** (moyenne = 10.0, 7.0, 12, 14, 16) pour statuts et mentions. | `src/test/.../NoteServiceTest.java` | Chaque borne a un test ; aucun écart d'arrondi. |
| C7 | P2 | **Centraliser les seuils et la pondération** (CC 30 % / Examen 70 %, seuils statut/mention) dans des constantes nommées, plutôt qu'en dur. | `service/NoteService.java` | Les valeurs sont des constantes documentées, réutilisables. |

---

# Équipe Persistance & Données
`dao/` · `dao/impl/` · `db/schema.sql` · `db/seed.sql` · `DatabaseConnection`

| # | P | Tâche | Fichiers | Fait quand… |
|---|---|-------|----------|-------------|
| D1 | P0 | **Pool de connexions (HikariCP)** pour remplacer la connexion unique partagée — résout le problème de concurrence avec les workers. Chaque DAO emprunte/rend une connexion. | `dao/DatabaseConnection.java`, `pom.xml`, tous les `dao/impl/*` | Plusieurs opérations DB simultanées ne se corrompent plus ; les `try-with-resources` rendent la connexion au pool. |
| D2 | P1 | **Index SQL** sur les clés étrangères et la requête de statistiques : `notes(ue_id, annee_id, session)`, `etudiants(filiere_id)`, `unites_enseignement(filiere_id)`. | `db/schema.sql` | Les requêtes de stats/listes utilisent un index (vérifié via `EXPLAIN`). |
| D3 | P1 | **Pagination des listes** (`lireTous` charge tout) : ajouter `lire(offset, limit)` aux DAO concernés. | `dao/IEtudiantDAO.java`, `dao/INoteDAO.java`, impls | Une table de 10 000 lignes ne charge pas tout en mémoire d'un coup. |
| D4 | P1 | **Recherche côté serveur** : `IEtudiantDAO.rechercher()` existe mais n'est pas câblée ; la recherche IHM est purement cliente. Exposer une recherche SQL (`LIKE`/`FULLTEXT`). | `dao/impl/EtudiantDAOImpl.java` | La recherche interroge la base au lieu de filtrer en mémoire. |
| D5 | P1 | **Transactions** : entourer les écritures multi-tables d'une transaction (`setAutoCommit(false)` + commit/rollback). | `dao/impl/*`, `DatabaseConnection` | Une écriture partielle est annulée proprement en cas d'erreur. |
| D6 | P2 | **Versionnement du schéma (Flyway ou Liquibase)** au lieu d'un `schema.sql` appliqué à la main. | `pom.xml`, `db/migrations/` | Les migrations sont numérotées et rejouables. |
| D7 | P2 | **DAO dédiés Filière et Année** : aujourd'hui regroupés dans `IReferenceDAO`. Séparer si le périmètre grossit. | `dao/` | Interfaces `IFiliereDAO` / `IAnneeDAO` claires (optionnel). |
| D8 | P2 | **Sécuriser la configuration** : ne pas stocker le mot de passe en clair ; lire depuis variables d'environnement avec repli. | `dao/DatabaseConnection.java`, `config.properties.example` | Le mot de passe peut venir de l'environnement ; documenté dans le README. |

---

# Équipe IHM Swing
`ui/` (panels, dialogs, components, theme)

| # | P | Tâche | Fichiers | Fait quand… |
|---|---|-------|----------|-------------|
| I1 | P1 | **Validation inline des formulaires** : bordure rouge + message sous le champ fautif (au lieu d'un `JOptionPane` seul). | `ui/dialogs/*Dialog.java` | Un champ invalide est signalé visuellement à côté du champ. |
| I2 | P1 | **États vides soignés** : message + action quand une table est vide (« Aucune UE — Ajouter une UE »). | `ui/panels/*Panel.java` | Chaque écran vide propose une action plutôt qu'un tableau blanc. |
| I3 | P1 | **Finaliser le thème sombre** : il utilise les défauts FlatDarkLaf ; vérifier contrastes, cartes, badges, sidebar en mode sombre. | `ui/theme/AppTheme.java`, `ColorPalette.java` | Tous les écrans sont lisibles et cohérents en sombre (captures à l'appui). |
| I4 | P1 | **Top 5 étudiants sur le tableau de bord** (mentionné dans le README, non implémenté). | `ui/panels/DashboardPanel.java`, service/DAO de tri | Le dashboard affiche les 5 meilleures moyennes. |
| I5 | P1 | **Combo étudiant filtrable** dans `SelecteurEtudiant` (recherche au clavier). | `ui/dialogs/SelecteurEtudiant.java` | On tape pour filtrer la liste d'étudiants. |
| I6 | P2 | **Icônes vectorielles** (FlatLaf SVG / FlatSVGIcon) pour la barre latérale et les boutons, au lieu de texte seul. | `ui/components/SidebarNav.java`, `pom.xml` | Navigation et boutons portent des icônes nettes à toute échelle. |
| I7 | P2 | **Notifications type « snackbar »** pour les succès (ajout/suppression) au lieu de rien ou d'un dialogue. | nouveau `ui/components/Snackbar.java` | Une action réussie affiche un retour discret non bloquant. |
| I8 | P2 | **Mémoriser l'état** : taille/position de la fenêtre, dernière année/UE sélectionnée, dernier écran. | `ui/MainFrame.java` (java.util.prefs) | Au relancement, l'app retrouve son contexte. |
| I9 | P2 | **Export enrichi** : choix des colonnes, export Excel (.xlsx) et/ou PDF du relevé. | `ui/panels/NotesPanel.java`, `util/ExportUtil.java` | Au moins un nouveau format d'export fonctionne. |
| I10 | P2 | **Accessibilité** : ordre de tabulation, raccourcis (Échap=annuler, Entrée=valider déjà partiel), libellés `setToolTipText`. | `ui/dialogs/*`, `ui/panels/*` | Navigation clavier complète sur un formulaire. |
| I11 | P2 | **Barre de statut** en pied de fenêtre (connexion DB, nombre d'éléments, dernière action). | `ui/MainFrame.java` | Un bandeau d'état permanent est visible. |

---

# Équipe Performance & Multithreading
`ui/workers/` · threads · cache · indicateurs de chargement

| # | P | Tâche | Fichiers | Fait quand… |
|---|---|-------|----------|-------------|
| M1 | P0 | **Sécuriser l'accès concurrent à la base** (avec Persistance) : aujourd'hui tous les workers partagent une seule `Connection`. Soit pool (cf. D1), soit sérialisation via un `ExecutorService` mono-thread dédié à la DB. | `ui/workers/*`, `dao/DatabaseConnection.java` | Lancer plusieurs chargements en rafale ne provoque ni exception ni données mélangées. |
| M2 | P1 | **Pool de threads partagé** au lieu d'un `SwingWorker` jetable par action ; centraliser via un `ExecutorService` applicatif. | nouveau `util/Taches.java` ou `AppContext`, `ui/workers/*` | Les tâches asynchrones passent par un pool unique réglable. |
| M3 | P1 | **Cache des données de référence** (filières, années) : actuellement re-requêtées à chaque navigation (`rafraichir()`). Mettre en cache avec invalidation lors d'un ajout/édition. | `service/` ou `AppContext`, `ui/panels/*` | Naviguer entre écrans ne relance pas les mêmes requêtes ; le cache s'invalide après modification du référentiel. |
| M4 | P1 | **Indicateur de chargement global** cohérent (overlay ou barre indéterminée) sur toutes les opérations longues ; certaines (référentiel) n'en ont pas. | `ui/components/` (nouveau), `ui/panels/*` | Toute opération > 200 ms montre un indicateur ; l'UI ne fige jamais. |
| M5 | P1 | **Annulation des tâches longues** : l'export CSV doit pouvoir être annulé. | `ui/workers/ExportWorker.java`, `NotesPanel` | Un bouton « Annuler » interrompt l'export proprement. |
| M6 | P1 | **Recherche avec anti-rebond (debounce)** : ne pas filtrer à chaque frappe mais après ~250 ms d'inactivité. | `ui/panels/NotesPanel.java`, `EtudiantsPanel.java`, `UEPanel.java` | Le filtrage ne se déclenche qu'une fois la saisie stabilisée. |
| M7 | P2 | **Chargement paginé / table virtualisée** côté IHM, en s'appuyant sur la pagination DAO (cf. D3). | `ui/components/*TableModel.java`, panels | Une grande table reste fluide au défilement. |
| M8 | P2 | **Mesure des performances** : journaliser le temps des requêtes lentes, page de diagnostic simple. | `util/`, `dao/impl/*` | Les requêtes > seuil sont tracées. |
| M9 | P2 | **Optimiser le démarrage** : différer la construction des panneaux non visibles (lazy init du `CardLayout`). | `ui/MainFrame.java` | Le premier affichage est plus rapide ; panneaux construits à la demande. |

---

# Idées transverses (à répartir / bonus)

| P | Idée | Équipe suggérée |
|---|------|-----------------|
| P1 | **Journalisation (SLF4J + Logback)** au lieu de `System.out`/`printStackTrace`. | Toutes |
| P1 | **Intégration continue GitHub Actions** : `mvn test` à chaque push/PR. | Persistance / Perf |
| P2 | **Internationalisation (FR/EN)** via `ResourceBundle`. | Core + IHM |
| P2 | **Authentification + rôles** (scolarité / enseignant / lecture seule). | Core + Persistance + IHM |
| P2 | **Installeur natif (`jpackage`)** pour livrer un exécutable sans Java préinstallé. | Perf |
| P2 | **Bulletin imprimable** par étudiant (toutes UE d'un semestre, moyenne pondérée). | Core + IHM |

---

> Astuce : commencez par les **P0** (concurrence DB) — ils conditionnent la stabilité
> de tout le reste. Puis les P1 de votre périmètre. Cochez les tâches dans une PR
> dédiée et liez-la à la ligne correspondante de ce tableau.
