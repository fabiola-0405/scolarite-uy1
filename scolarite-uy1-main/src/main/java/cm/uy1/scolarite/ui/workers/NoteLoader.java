package cm.uy1.scolarite.ui.workers;

import cm.uy1.scolarite.dao.INoteDAO;
import cm.uy1.scolarite.model.Note;
import cm.uy1.scolarite.model.Session;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class NoteLoader extends SwingWorker<List<Note>, Void> {

    private final INoteDAO dao;
    private final int ueId;
    private final int anneeId;
    private final Session session;
    private final Consumer<List<Note>> onSuccess;
    private final Consumer<Exception> onError;

    public NoteLoader(INoteDAO dao, int ueId, int anneeId, Session session,
                      Consumer<List<Note>> onSuccess, Consumer<Exception> onError) {
        this.dao = dao; this.ueId = ueId; this.anneeId = anneeId; this.session = session;
        this.onSuccess = onSuccess; this.onError = onError;
    }

    @Override
    protected List<Note> doInBackground() throws Exception {
        return dao.lireParUE(ueId, anneeId, session);
    }

    @Override
    protected void done() {
        try { onSuccess.accept(get()); }
        catch (ExecutionException e) { onError.accept((Exception) e.getCause()); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
