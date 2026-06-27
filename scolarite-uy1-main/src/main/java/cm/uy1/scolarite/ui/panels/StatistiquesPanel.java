package cm.uy1.scolarite.ui.panels;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IReferenceDAO;
import cm.uy1.scolarite.dao.IUEDAO;
import cm.uy1.scolarite.model.*;
import cm.uy1.scolarite.service.StatistiquesService;
import cm.uy1.scolarite.service.StatistiquesUE;
import cm.uy1.scolarite.ui.Rafraichissable;
import cm.uy1.scolarite.ui.components.CamembertStatut;
import cm.uy1.scolarite.ui.components.RoundedPanel;
import cm.uy1.scolarite.ui.components.StatCard;
import cm.uy1.scolarite.ui.components.WrapLayout;
import cm.uy1.scolarite.ui.theme.AppTheme;
import cm.uy1.scolarite.ui.theme.ColorPalette;
import cm.uy1.scolarite.ui.workers.StatsWorker;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;

public class StatistiquesPanel extends JPanel implements Rafraichissable {

    private final StatistiquesService statistiquesService;
    private final IUEDAO ueDAO;
    private final IReferenceDAO referenceDAO;
    private boolean rafraichissementEnCours = false;

    private final JComboBox<AnneeAcademique> comboAnnee = new JComboBox<>();
    private final JComboBox<UniteEnseignement> comboUE = new JComboBox<>();
    private final JComboBox<Session> comboSession = new JComboBox<>(Session.values());

    private final StatCard carteTotal      = new StatCard("0", "Notes saisies", ColorPalette.PRIMARY);
    private final StatCard carteTaux       = new StatCard("0 %", "Taux d'admission", ColorPalette.ADMIS);
    private final StatCard carteMoyenne    = new StatCard("0.00", "Moyenne générale", ColorPalette.ACCENT);
    private final StatCard carteRattrapage = new StatCard("0", "Rattrapage", ColorPalette.RATTRAPAGE);
    private final CamembertStatut camembert = new CamembertStatut();

    public StatistiquesPanel(StatistiquesService statistiquesService, IUEDAO ueDAO,
                             IReferenceDAO referenceDAO) {
        this.statistiquesService = statistiquesService;
        this.ueDAO = ueDAO;
        this.referenceDAO = referenceDAO;
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(construireBarre(), BorderLayout.NORTH);

        JPanel cartes = new JPanel(new GridLayout(1, 4, 16, 0));
        cartes.setOpaque(false);
        cartes.add(carteTotal);
        cartes.add(carteTaux);
        cartes.add(carteMoyenne);
        cartes.add(carteRattrapage);

        JPanel centre = new JPanel(new BorderLayout(0, 16));
        centre.setOpaque(false);
        centre.add(cartes, BorderLayout.NORTH);
        centre.add(carteGraphique(), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        chargerReferences();
    }

    private JPanel construireBarre() {
        JPanel haut = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        haut.add(new JLabel("Année :"));   haut.add(comboAnnee);
        haut.add(new JLabel("UE :"));       haut.add(comboUE);
        haut.add(new JLabel("Session :"));  haut.add(comboSession);
        comboAnnee.addActionListener(e -> recharger());
        comboUE.addActionListener(e -> recharger());
        comboSession.addActionListener(e -> recharger());
        return haut;
    }

    private void chargerReferences() {
        rafraichir();
    }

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
    public void rafraichir() {
        try {
            rafraichissementEnCours = true;
            int anneeId = comboAnnee.getSelectedItem() instanceof AnneeAcademique a ? a.getId() : -1;
            int ueId = comboUE.getSelectedItem() instanceof UniteEnseignement u ? u.getId() : -1;

            comboAnnee.removeAllItems();
            for (AnneeAcademique a : referenceDAO.lireAnnees()) {
                comboAnnee.addItem(a);
                if (a.getId() == anneeId) comboAnnee.setSelectedItem(a);
            }
            comboUE.removeAllItems();
            for (UniteEnseignement u : ueDAO.lireTous()) {
                comboUE.addItem(u);
                if (u.getId() == ueId) comboUE.setSelectedItem(u);
            }
        } catch (DAOException ex) {
            afficherErreur(ex);
        } finally {
            rafraichissementEnCours = false;
        }
        recharger();
    }

    private void recharger() {
        if (rafraichissementEnCours) return;
        AnneeAcademique annee = (AnneeAcademique) comboAnnee.getSelectedItem();
        UniteEnseignement ue = (UniteEnseignement) comboUE.getSelectedItem();
        Session session = (Session) comboSession.getSelectedItem();
        if (annee == null || ue == null || session == null) return;
        new StatsWorker(statistiquesService, ue.getId(), annee.getId(), session,
            this::afficher, this::afficherErreur).execute();
    }

    private void afficher(StatistiquesUE s) {
        carteTotal.setValeur(String.valueOf(s.getTotal()));
        carteTaux.setValeur(String.format(Locale.ROOT, "%.1f %%", s.getTauxAdmission()));
        carteMoyenne.setValeur(String.format(Locale.ROOT, "%.2f", s.getMoyenneGenerale()));
        carteRattrapage.setValeur(String.valueOf(s.getNbRattrapage()));
        camembert.setStatistiques(s);
    }

    private void afficherErreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
