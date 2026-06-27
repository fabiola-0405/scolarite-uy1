package cm.uy1.scolarite.ui.workers;

import cm.uy1.scolarite.dao.IEtudiantDAO;
import cm.uy1.scolarite.model.Etudiant;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class EtudiantLoader extends SwingWorker<List<Etudiant>, Void> {

    private final IEtudiantDAO dao;
    private final Consumer<List<Etudiant>> onSuccess;
    private final Consumer<Exception> onError;

    public EtudiantLoader(IEtudiantDAO dao, Consumer<List<Etudiant>> onSuccess,
                          Consumer<Exception> onError) {
        this.dao = dao; this.onSuccess = onSuccess; this.onError = onError;
    }

    @Override
    protected List<Etudiant> doInBackground() throws Exception {
        return dao.lireTous();
    }

    @Override
    protected void done() {
        try {
            onSuccess.accept(get());
        } catch (ExecutionException e) {
            onError.accept((Exception) e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
