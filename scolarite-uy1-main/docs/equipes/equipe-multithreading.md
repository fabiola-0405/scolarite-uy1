# Équipe Performance & Multithreading

**Membres :** 2 étudiants  
**Périmètre :** `ui/workers/` (SwingWorker) · `util/ExportUtil.java` · thread horloge de `MainFrame`

## Responsabilités

Garantir que l'interface ne gèle **jamais** : toute opération longue (accès DB, export,
calcul de stats) s'exécute hors de l'Event Dispatch Thread (EDT).

**Contrat envers les autres équipes :**
- Fournir des `SwingWorker` réutilisables que les panels branchent via des callbacks
- Garantir que les mises à jour d'UI passent par `done()` ou `SwingUtilities.invokeLater()`
- Aucun worker ne contient de SQL : ils appellent les DAO (Persistance) et le service (Core)

---

## Rappel des règles EDT

| Règle | Pourquoi |
|---|---|
| `doInBackground()` ne touche **jamais** à Swing | S'exécute hors EDT — accès UI = corruption |
| `done()` s'exécute sur l'EDT | Seul endroit sûr pour modifier les composants |
| Mises à jour de progression via `publish()`/`process()` | Garde l'EDT fluide |
| Thread horloge → `SwingUtilities.invokeLater()` | Un thread brut n'est pas sur l'EDT |

---

## Fichiers assignés

| Fichier | Membre |
|---|---|
| `workers/EtudiantLoader.java` | Membre 9 |
| `workers/NoteLoader.java` | Membre 9 |
| `workers/StatsWorker.java` | Membre 9 |
| `workers/ExportWorker.java` | Membre 10 |
| `util/ExportUtil.java` | Membre 10 |
| Thread horloge dans `MainFrame` | Membre 10 |

---

## Spécifications

### Pattern générique d'un loader

```java
public class NoteLoader extends SwingWorker<List<Note>, Void> {
    private final INoteDAO            noteDAO;
    private final int                 ueId;
    private final int                 anneeId;
    private final Session             session;
    private final Consumer<List<Note>> onSuccess;
    private final Consumer<Exception>  onError;

    public NoteLoader(INoteDAO dao, int ueId, int anneeId, Session session,
                      Consumer<List<Note>> onSuccess, Consumer<Exception> onError) {
        this.noteDAO   = dao;
        this.ueId      = ueId;
        this.anneeId   = anneeId;
        this.session   = session;
        this.onSuccess = onSuccess;
        this.onError   = onError;
    }

    @Override
    protected List<Note> doInBackground() throws Exception {
        return noteDAO.lireParUE(ueId, anneeId, session);   // hors EDT
    }

    @Override
    protected void done() {                                  // sur EDT
        try {
            onSuccess.accept(get());
        } catch (ExecutionException e) {
            onError.accept((Exception) e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

Le panel branche le worker ainsi :

```java
// Dans NotesPanel — aucun accès direct au DAO ailleurs que via le worker
progressBar.setIndeterminate(true);
new NoteLoader(noteDAO, ueId, anneeId, session,
    notes -> { tableModel.setNotes(notes); progressBar.setIndeterminate(false); },
    err   -> { afficherErreur(err);        progressBar.setIndeterminate(false); }
).execute();
```

### `StatsWorker.java`

Charge `StatistiquesUE` via `StatistiquesService.calculer(ueId, anneeId, session)`.  
Met à jour les 4 `StatCard` du dashboard dans `done()`.

### `ExportWorker.java` — barre de progression déterminée

```java
public class ExportWorker extends SwingWorker<Void, Integer> {
    // publish(pourcentage) au fil de l'écriture des lignes
    @Override
    protected Void doInBackground() throws Exception {
        int total = notes.size();
        for (int i = 0; i < total; i++) {
            ExportUtil.ecrireLigne(writer, notes.get(i));
            publish((i + 1) * 100 / total);
        }
        return null;
    }

    @Override
    protected void process(List<Integer> chunks) {
        progressBar.setValue(chunks.get(chunks.size() - 1));   // dernier %
    }

    @Override
    protected void done() {
        progressBar.setValue(100);
        JOptionPane.showMessageDialog(parent, "Export terminé : " + fichier.getName());
    }
}
```

### `ExportUtil.java`

```java
// Format CSV : Matricule;Nom;Prénom;Filière;Niveau;UE;Année;CC;Examen;Moyenne;Mention;Statut
public class ExportUtil {
    public static void exporterCSV(List<Note> notes, File fichier) throws IOException {
        try (PrintWriter w = new PrintWriter(
                 new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            w.println("Matricule;Nom;Prénom;Filière;Niveau;UE;Année;CC;Examen;Moyenne;Mention;Statut");
            for (Note n : notes) ecrireLigne(w, n);
        }
    }
    static void ecrireLigne(PrintWriter w, Note n) { ... }
}
```

### Thread horloge (`MainFrame`)

```java
private void demarrerHorloge() {
    Thread horloge = new Thread(() -> {
        while (!Thread.currentThread().isInterrupted()) {
            String heure = LocalTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            SwingUtilities.invokeLater(() -> labelHeure.setText(heure));
            try { Thread.sleep(1000); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    });
    horloge.setDaemon(true);   // ne bloque pas la fermeture de l'app
    horloge.start();
}
```

---

## Tableau récapitulatif des workers

| Opération | Worker | Indicateur UI |
|---|---|---|
| Chargement liste étudiants | `EtudiantLoader` | `JProgressBar` indéterminée |
| Chargement notes (UE, année, session) | `NoteLoader` | `JProgressBar` indéterminée |
| Calcul stats globales | `StatsWorker` | spinner sur les `StatCard` |
| Export CSV | `ExportWorker` | barre de progression 0→100 % |
| Horloge temps réel | thread daemon | label dans la barre de titre |

---

## Points de vigilance

1. **Jamais de Swing dans `doInBackground()`** — uniquement DAO + service
2. **`get()` toujours dans `done()`** entouré d'un try/catch (`ExecutionException`)
3. **Threads daemon** pour l'horloge — sinon l'application ne se ferme pas
4. **Pas de `Thread.sleep()` sur l'EDT** — gèle l'interface
5. **Réutilisabilité** : un worker prend ses callbacks en paramètre, il n'importe aucun panel
