package cm.uy1.scolarite.ui.workers;

import cm.uy1.scolarite.model.Note;
import cm.uy1.scolarite.util.ExportUtil;

import javax.swing.*;
import java.awt.Component;
import java.io.File;
import java.util.List;

public class ExportWorker extends SwingWorker<Void, Void> {

    private final List<Note> notes;
    private final File fichier;
    private final JProgressBar progress;
    private final Component parent;

    public ExportWorker(List<Note> notes, File fichier, JProgressBar progress, Component parent) {
        this.notes = notes; this.fichier = fichier; this.progress = progress; this.parent = parent;
    }

    @Override
    protected Void doInBackground() throws Exception {
        ExportUtil.exporterCSV(notes, fichier);
        return null;
    }

    @Override
    protected void done() {
        if (progress != null) progress.setVisible(false);
        try {
            get();
            JOptionPane.showMessageDialog(parent,
                "Export terminé : " + fichier.getName(), "Export", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            JOptionPane.showMessageDialog(parent,
                "Échec de l'export : " + cause.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
