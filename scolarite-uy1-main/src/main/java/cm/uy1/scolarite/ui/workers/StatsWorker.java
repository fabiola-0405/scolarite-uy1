package cm.uy1.scolarite.ui.workers;

import cm.uy1.scolarite.model.Session;
import cm.uy1.scolarite.service.StatistiquesService;
import cm.uy1.scolarite.service.StatistiquesUE;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class StatsWorker extends SwingWorker<StatistiquesUE, Void> {

    private final StatistiquesService service;
    private final int ueId;
    private final int anneeId;
    private final Session session;
    private final Consumer<StatistiquesUE> onSuccess;
    private final Consumer<Exception> onError;

    public StatsWorker(StatistiquesService service, int ueId, int anneeId, Session session,
                       Consumer<StatistiquesUE> onSuccess, Consumer<Exception> onError) {
        this.service = service; this.ueId = ueId; this.anneeId = anneeId; this.session = session;
        this.onSuccess = onSuccess; this.onError = onError;
    }

    @Override
    protected StatistiquesUE doInBackground() throws Exception {
        return service.calculer(ueId, anneeId, session);
    }

    @Override
    protected void done() {
        try { onSuccess.accept(get()); }
        catch (ExecutionException e) { onError.accept((Exception) e.getCause()); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
