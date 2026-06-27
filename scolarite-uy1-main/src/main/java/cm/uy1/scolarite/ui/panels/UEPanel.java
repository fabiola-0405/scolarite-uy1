package cm.uy1.scolarite.ui.panels;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IReferenceDAO;
import cm.uy1.scolarite.dao.IUEDAO;
import cm.uy1.scolarite.model.Filiere;
import cm.uy1.scolarite.model.UniteEnseignement;
import cm.uy1.scolarite.ui.Rafraichissable;
import cm.uy1.scolarite.ui.components.UETableModel;
import cm.uy1.scolarite.ui.components.WrapLayout;
import cm.uy1.scolarite.ui.dialogs.UEDialog;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class UEPanel extends JPanel implements Rafraichissable {

    private final IUEDAO ueDAO;
    private final IReferenceDAO referenceDAO;
    private final UETableModel model = new UETableModel(List.of());
    private final JTable table = new JTable(model);
    private final TableRowSorter<UETableModel> sorter = new TableRowSorter<>(model);
    private final JTextField recherche = new JTextField(18);
    private final JProgressBar progress = new JProgressBar();

    public UEPanel(IUEDAO ueDAO, IReferenceDAO referenceDAO) {
        this.ueDAO = ueDAO;
        this.referenceDAO = referenceDAO;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        table.setRowSorter(sorter);

        JButton ajouter = cm.uy1.scolarite.ui.theme.AppTheme.primaire(new JButton("+  Ajouter"));
        ajouter.addActionListener(e -> ouvrirDialog(null));
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(e -> modifierSelection());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> supprimerSelection());

        JPanel barre = new JPanel(new WrapLayout(FlowLayout.LEFT, 5, 5));
        barre.add(ajouter); barre.add(modifier); barre.add(supprimer);
        barre.add(new JLabel("   Recherche :"));
        recherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrer(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
        });
        barre.add(recherche);

        progress.setVisible(false);

        add(barre, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(progress, BorderLayout.SOUTH);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) modifierSelection();
            }
        });

        recharger();
    }

    @Override
    public void rafraichir() { recharger(); }

    private void filtrer() {
        String q = recherche.getText();
        sorter.setRowFilter(q.isBlank() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }

    private void recharger() {
        progress.setVisible(true);
        progress.setIndeterminate(true);
        new SwingWorker<List<UniteEnseignement>, Void>() {
            @Override protected List<UniteEnseignement> doInBackground() throws Exception {
                return ueDAO.lireTous();
            }
            @Override protected void done() {
                try {
                    model.setUEs(get());
                } catch (ExecutionException e) {
                    afficherErreur((Exception) e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    progress.setVisible(false);
                }
            }
        }.execute();
    }

    private void ouvrirDialog(UniteEnseignement existant) {
        try {
            List<Filiere> filieres = referenceDAO.lireFilieres();
            UEDialog dialog = new UEDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), existant, filieres);
            UniteEnseignement resultat = dialog.showDialog();
            if (resultat == null) return;
            if (existant == null) ueDAO.inserer(resultat);
            else ueDAO.mettreAJour(resultat);
            recharger();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void modifierSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        ouvrirDialog(model.getUEAt(table.convertRowIndexToModel(row)));
    }

    private void supprimerSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        UniteEnseignement u = model.getUEAt(table.convertRowIndexToModel(row));
        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer l'UE " + u.getCode() + " ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        try {
            ueDAO.supprimer(u.getId());
            recharger();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void afficherErreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur",
            JOptionPane.ERROR_MESSAGE);
    }
}
