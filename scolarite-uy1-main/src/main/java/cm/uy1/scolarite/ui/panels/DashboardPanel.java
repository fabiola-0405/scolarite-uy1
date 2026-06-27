package cm.uy1.scolarite.ui.panels;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IEtudiantDAO;
import cm.uy1.scolarite.dao.IReferenceDAO;
import cm.uy1.scolarite.dao.IUEDAO;
import cm.uy1.scolarite.model.AnneeAcademique;
import cm.uy1.scolarite.model.Session;
import cm.uy1.scolarite.model.UniteEnseignement;
import cm.uy1.scolarite.service.StatistiquesService;
import cm.uy1.scolarite.service.StatistiquesUE;
import cm.uy1.scolarite.ui.Rafraichissable;
import cm.uy1.scolarite.ui.components.CamembertStatut;
import cm.uy1.scolarite.ui.components.RoundedPanel;
import cm.uy1.scolarite.ui.components.StatCard;
import cm.uy1.scolarite.ui.theme.AppTheme;
import cm.uy1.scolarite.ui.theme.ColorPalette;
import cm.uy1.scolarite.ui.workers.StatsWorker;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class DashboardPanel extends JPanel implements Rafraichissable {

    private final IEtudiantDAO etudiantDAO;
    private final StatistiquesService statistiquesService;
    private final IUEDAO ueDAO;
    private final IReferenceDAO referenceDAO;

    private final StatCard carteEtudiants  = new StatCard("…", "Étudiants inscrits", ColorPalette.PRIMARY);
    private final StatCard carteTaux       = new StatCard("…", "Taux d'admission", ColorPalette.ADMIS);
    private final StatCard carteMoyenne    = new StatCard("…", "Moyenne générale", ColorPalette.ACCENT);
    private final StatCard carteRattrapage = new StatCard("…", "Rattrapage", ColorPalette.RATTRAPAGE);
    private final CamembertStatut camembert = new CamembertStatut();
    private final JLabel sousTitre = new JLabel(" ");

    public DashboardPanel(IEtudiantDAO etudiantDAO, StatistiquesService statistiquesService,
                          IUEDAO ueDAO, IReferenceDAO referenceDAO) {
        this.etudiantDAO = etudiantDAO;
        this.statistiquesService = statistiquesService;
        this.ueDAO = ueDAO;
        this.referenceDAO = referenceDAO;
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Tableau de bord");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titre, BorderLayout.NORTH);
        entete.add(sousTitre, BorderLayout.SOUTH);
        add(entete, BorderLayout.NORTH);

        JPanel cartes = new JPanel(new GridLayout(1, 4, 16, 0));
        cartes.setOpaque(false);
        cartes.add(carteEtudiants);
        cartes.add(carteTaux);
        cartes.add(carteMoyenne);
        cartes.add(carteRattrapage);

        JPanel centre = new JPanel(new BorderLayout(0, 16));
        centre.setOpaque(false);
        centre.add(cartes, BorderLayout.NORTH);
        centre.add(carteGraphique(), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        charger();
    }

    /** Carte blanche élevée contenant le titre et l'anneau de répartition. */
    private JComponent carteGraphique() {
        RoundedPanel carte = new RoundedPanel(16);
        carte.setBackground(ColorPalette.BG_CARD);
        carte.setLayout(new BorderLayout(0, 4));
        carte.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        JLabel t = new JLabel("Répartition des statuts");
        t.setFont(AppTheme.police(Font.BOLD, 15f));
        t.setForeground(ColorPalette.TEXT_PRIMARY);
        carte.add(t, BorderLayout.NORTH);
        carte.add(camembert, BorderLayout.CENTER);
        return carte;
    }

    @Override
    public void rafraichir() { charger(); }

    private void charger() {
        // Nombre d'étudiants (hors EDT)
        new SwingWorker<Integer, Void>() {
            @Override protected Integer doInBackground() throws Exception {
                return etudiantDAO.lireTous().size();
            }
            @Override protected void done() {
                try { carteEtudiants.setValeur(String.valueOf(get())); }
                catch (ExecutionException e) { carteEtudiants.setValeur("—"); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }.execute();

        // Statistiques de la première UE / première année disponibles
        try {
            List<AnneeAcademique> annees = referenceDAO.lireAnnees();
            List<UniteEnseignement> ues = ueDAO.lireTous();
            if (annees.isEmpty() || ues.isEmpty()) {
                sousTitre.setText("Aucune UE ou année enregistrée.");
                return;
            }
            AnneeAcademique annee = annees.get(0);
            UniteEnseignement ue = ues.get(0);
            sousTitre.setText("Aperçu : " + ue.getCode() + " — " + ue + " · " + annee.getLibelle());
            new StatsWorker(statistiquesService, ue.getId(), annee.getId(),
                Session.SESSION_NORMALE, this::afficherStats, this::afficherErreur).execute();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void afficherStats(StatistiquesUE s) {
        carteTaux.setValeur(String.format(Locale.ROOT, "%.1f %%", s.getTauxAdmission()));
        carteMoyenne.setValeur(String.format(Locale.ROOT, "%.2f", s.getMoyenneGenerale()));
        carteRattrapage.setValeur(String.valueOf(s.getNbRattrapage()));
        camembert.setStatistiques(s);
    }

    private void afficherErreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
