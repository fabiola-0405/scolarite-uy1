package cm.uy1.scolarite.ui.panels;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IReferenceDAO;
import cm.uy1.scolarite.model.AnneeAcademique;
import cm.uy1.scolarite.model.Filiere;
import cm.uy1.scolarite.ui.Rafraichissable;
import cm.uy1.scolarite.ui.components.AnneeTableModel;
import cm.uy1.scolarite.ui.components.FiliereTableModel;
import cm.uy1.scolarite.ui.components.WrapLayout;
import cm.uy1.scolarite.ui.dialogs.AnneeDialog;
import cm.uy1.scolarite.ui.dialogs.FiliereDialog;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Gestion du référentiel : filières et années académiques. Deux onglets, chacun avec un
 * CRUD complet. Alimente les combos des autres écrans (Étudiants, UE, Notes, Statistiques).
 */
public class ReferentielPanel extends JPanel implements Rafraichissable {

    private final IReferenceDAO referenceDAO;

    private final FiliereTableModel filiereModel = new FiliereTableModel(List.of());
    private final JTable filiereTable = new JTable(filiereModel);
    private final AnneeTableModel anneeModel = new AnneeTableModel(List.of());
    private final JTable anneeTable = new JTable(anneeModel);

    public ReferentielPanel(IReferenceDAO referenceDAO) {
        this.referenceDAO = referenceDAO;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Filières", construireOngletFiliere());
        onglets.addTab("Années académiques", construireOngletAnnee());
        add(onglets, BorderLayout.CENTER);

        rafraichir();
    }

    // ------------------------------------------------------------------ Filières

    private JPanel construireOngletFiliere() {
        JPanel panel = new JPanel(new BorderLayout());

        JButton ajouter = cm.uy1.scolarite.ui.theme.AppTheme.primaire(new JButton("+  Ajouter"));
        ajouter.addActionListener(e -> ouvrirFiliere(null));
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(e -> modifierFiliere());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> supprimerFiliere());

        JPanel barre = new JPanel(new WrapLayout(FlowLayout.LEFT, 5, 5));
        barre.add(ajouter); barre.add(modifier); barre.add(supprimer);

        filiereTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && filiereTable.getSelectedRow() >= 0) modifierFiliere();
            }
        });

        panel.add(barre, BorderLayout.NORTH);
        panel.add(new JScrollPane(filiereTable), BorderLayout.CENTER);
        return panel;
    }

    private void ouvrirFiliere(Filiere existant) {
        Filiere resultat = new FiliereDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), existant).showDialog();
        if (resultat == null) return;
        try {
            if (existant == null) referenceDAO.insererFiliere(resultat);
            else referenceDAO.mettreAJourFiliere(resultat);
            chargerFilieres();
        } catch (DAOException ex) {
            afficherErreur(ex.isDuplicateKey()
                ? new DAOException("Le code « " + resultat.getCode() + " » existe déjà.") : ex);
        }
    }

    private void modifierFiliere() {
        int row = filiereTable.getSelectedRow();
        if (row < 0) return;
        ouvrirFiliere(filiereModel.getFiliereAt(row));
    }

    private void supprimerFiliere() {
        int row = filiereTable.getSelectedRow();
        if (row < 0) return;
        Filiere f = filiereModel.getFiliereAt(row);
        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer la filière " + f.getCode() + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        try {
            referenceDAO.supprimerFiliere(f.getId());
            chargerFilieres();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    // ------------------------------------------------------------ Années académiques

    private JPanel construireOngletAnnee() {
        JPanel panel = new JPanel(new BorderLayout());

        JButton ajouter = cm.uy1.scolarite.ui.theme.AppTheme.primaire(new JButton("+  Ajouter"));
        ajouter.addActionListener(e -> ouvrirAnnee(null));
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(e -> modifierAnnee());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> supprimerAnnee());

        JPanel barre = new JPanel(new WrapLayout(FlowLayout.LEFT, 5, 5));
        barre.add(ajouter); barre.add(modifier); barre.add(supprimer);

        anneeTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && anneeTable.getSelectedRow() >= 0) modifierAnnee();
            }
        });

        panel.add(barre, BorderLayout.NORTH);
        panel.add(new JScrollPane(anneeTable), BorderLayout.CENTER);
        return panel;
    }

    private void ouvrirAnnee(AnneeAcademique existant) {
        AnneeAcademique resultat = new AnneeDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), existant).showDialog();
        if (resultat == null) return;
        try {
            if (existant == null) referenceDAO.insererAnnee(resultat);
            else referenceDAO.mettreAJourAnnee(resultat);
            chargerAnnees();
        } catch (DAOException ex) {
            afficherErreur(ex.isDuplicateKey()
                ? new DAOException("L'année « " + resultat.getLibelle() + " » existe déjà.") : ex);
        }
    }

    private void modifierAnnee() {
        int row = anneeTable.getSelectedRow();
        if (row < 0) return;
        ouvrirAnnee(anneeModel.getAnneeAt(row));
    }

    private void supprimerAnnee() {
        int row = anneeTable.getSelectedRow();
        if (row < 0) return;
        AnneeAcademique a = anneeModel.getAnneeAt(row);
        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer l'année " + a.getLibelle() + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        try {
            referenceDAO.supprimerAnnee(a.getId());
            chargerAnnees();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    // --------------------------------------------------------------------- Commun

    @Override
    public void rafraichir() {
        chargerFilieres();
        chargerAnnees();
    }

    private void chargerFilieres() {
        new SwingWorker<List<Filiere>, Void>() {
            @Override protected List<Filiere> doInBackground() throws Exception {
                return referenceDAO.lireFilieres();
            }
            @Override protected void done() {
                try { filiereModel.setFilieres(get()); }
                catch (java.util.concurrent.ExecutionException e) { afficherErreur((Exception) e.getCause()); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }.execute();
    }

    private void chargerAnnees() {
        new SwingWorker<List<AnneeAcademique>, Void>() {
            @Override protected List<AnneeAcademique> doInBackground() throws Exception {
                return referenceDAO.lireAnnees();
            }
            @Override protected void done() {
                try { anneeModel.setAnnees(get()); }
                catch (java.util.concurrent.ExecutionException e) { afficherErreur((Exception) e.getCause()); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }.execute();
    }

    private void afficherErreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
