package cm.uy1.scolarite.ui.panels;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IEtudiantDAO;
import cm.uy1.scolarite.dao.IReferenceDAO;
import cm.uy1.scolarite.model.Etudiant;
import cm.uy1.scolarite.model.Filiere;
import cm.uy1.scolarite.ui.Rafraichissable;
import cm.uy1.scolarite.ui.components.EtudiantTableModel;
import cm.uy1.scolarite.ui.components.WrapLayout;
import cm.uy1.scolarite.ui.dialogs.EtudiantDialog;
import cm.uy1.scolarite.ui.workers.EtudiantLoader;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class EtudiantsPanel extends JPanel implements Rafraichissable {

    private final IEtudiantDAO etudiantDAO;
    private final IReferenceDAO referenceDAO;
    private final EtudiantTableModel model = new EtudiantTableModel(List.of());
    private final JTable table = new JTable(model);
    private final TableRowSorter<EtudiantTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField recherche = new JTextField(18);
    private final JProgressBar progress = new JProgressBar();

    public EtudiantsPanel(IEtudiantDAO etudiantDAO, IReferenceDAO referenceDAO) {
        this.etudiantDAO = etudiantDAO;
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

        progress.setIndeterminate(false);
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

    private void recharger() {
        progress.setVisible(true);
        progress.setIndeterminate(true);
        new EtudiantLoader(etudiantDAO,
            liste -> { model.setEtudiants(liste); progress.setVisible(false); },
            err   -> { afficherErreur(err); progress.setVisible(false); }
        ).execute();
    }

    private void filtrer() {
        String q = recherche.getText();
        sorter.setRowFilter(q.isBlank() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }

    private void ouvrirDialog(Etudiant existant) {
        try {
            List<Filiere> filieres = referenceDAO.lireFilieres();
            EtudiantDialog dialog = new EtudiantDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), existant, filieres);
            Etudiant resultat = dialog.showDialog();
            if (resultat == null) return;
            if (existant == null) etudiantDAO.inserer(resultat);
            else etudiantDAO.mettreAJour(resultat);
            recharger();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void modifierSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        ouvrirDialog(model.getEtudiantAt(table.convertRowIndexToModel(row)));
    }

    private void supprimerSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Etudiant e = model.getEtudiantAt(table.convertRowIndexToModel(row));
        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer l'étudiant " + e.getNomComplet() + " ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        try {
            etudiantDAO.supprimer(e.getId());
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
