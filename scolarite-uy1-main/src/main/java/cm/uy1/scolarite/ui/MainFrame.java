package cm.uy1.scolarite.ui;

import cm.uy1.scolarite.AppContext;
import cm.uy1.scolarite.ui.components.SidebarNav;
import cm.uy1.scolarite.ui.panels.*;
import cm.uy1.scolarite.ui.theme.AppTheme;
import cm.uy1.scolarite.ui.theme.ColorPalette;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel centre = new JPanel(cardLayout);
    private final JLabel heureLabel = new JLabel();
    private final Map<String, JComponent> panneaux = new HashMap<>();
    private final AppContext ctx;
    private Thread horloge;

    public MainFrame(AppContext ctx) {
        this.ctx = ctx;
        setTitle("Scolarité UY1 — Gestion des notes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(construireHeader(), BorderLayout.NORTH);
        add(new SidebarNav(this::afficherPanneau), BorderLayout.WEST);
        add(centre, BorderLayout.CENTER);

        enregistrer("dashboard", new DashboardPanel(ctx.etudiantDAO, ctx.statistiquesService,
            ctx.ueDAO, ctx.referenceDAO));
        enregistrer("etudiants", new EtudiantsPanel(ctx.etudiantDAO, ctx.referenceDAO));
        enregistrer("ue", new UEPanel(ctx.ueDAO, ctx.referenceDAO));
        enregistrer("notes", new NotesPanel(ctx.noteDAO, ctx.ueDAO, ctx.referenceDAO,
            ctx.etudiantDAO, ctx.noteService));
        enregistrer("statistiques", new StatistiquesPanel(ctx.statistiquesService, ctx.ueDAO,
            ctx.referenceDAO));
        enregistrer("referentiel", new ReferentielPanel(ctx.referenceDAO));

        demarrerHorloge();
    }

    private void enregistrer(String cle, JComponent panneau) {
        panneaux.put(cle, panneau);
        centre.add(panneau, cle);
    }

    private JPanel construireHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ColorPalette.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, ColorPalette.BORDER),
            BorderFactory.createEmptyBorder(14, 24, 14, 24)));

        JLabel titre = new JLabel("Université de Yaoundé I — Scolarité");
        titre.setForeground(ColorPalette.TEXT_PRIMARY);
        titre.setFont(AppTheme.police(Font.BOLD, 16f));
        header.add(titre, BorderLayout.WEST);

        heureLabel.setForeground(ColorPalette.TEXT_MUTED);
        heureLabel.setFont(AppTheme.police(Font.PLAIN, 13f));
        JButton theme = new JButton("Thème");
        theme.setFocusPainted(false);
        theme.addActionListener(e -> AppTheme.toggleDark(this));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        droite.setOpaque(false);
        droite.add(construireSelecteurEchelle());
        droite.add(heureLabel);
        droite.add(theme);
        header.add(droite, BorderLayout.EAST);
        return header;
    }

    /** Sélecteur d'échelle d'affichage (HiDPI). « Auto » suit le facteur du système. */
    private JComponent construireSelecteurEchelle() {
        String[] options = {"Auto", "100 %", "125 %", "150 %", "175 %", "200 %"};
        JComboBox<String> combo = new JComboBox<>(options);
        combo.setFocusable(false);
        combo.setToolTipText("Taille de l'affichage");

        if (AppTheme.echelleAutomatique()) {
            combo.setSelectedIndex(0);
        } else {
            combo.setSelectedItem(Math.round(AppTheme.echelleCourante() * 100) + " %");
        }

        combo.addActionListener(e -> {
            int i = combo.getSelectedIndex();
            double total = (i <= 0) ? 0 : Integer.parseInt(
                ((String) combo.getSelectedItem()).replace("%", "").trim()) / 100.0;
            AppTheme.definirEchelle(total);
            reconstruire();
        });

        JPanel boite = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        boite.setOpaque(false);
        JLabel lbl = new JLabel("Affichage :");
        lbl.setForeground(ColorPalette.TEXT_MUTED);
        lbl.setFont(AppTheme.police(Font.PLAIN, 13f));
        boite.add(lbl);
        boite.add(combo);
        return boite;
    }

    /** Recrée la fenêtre pour appliquer une nouvelle échelle (polices recalculées). */
    private void reconstruire() {
        Rectangle bornes = getBounds();
        int etat = getExtendedState();
        String vueCourante = vueAffichee();
        if (horloge != null) horloge.interrupt();
        dispose();
        SwingUtilities.invokeLater(() -> {
            FlatLaf.updateUI();
            MainFrame nouvelle = new MainFrame(ctx);
            nouvelle.setBounds(bornes);
            nouvelle.setExtendedState(etat);
            if (vueCourante != null) nouvelle.afficherPanneau(vueCourante);
            nouvelle.setVisible(true);
        });
    }

    private String vueAffichee() {
        for (var e : panneaux.entrySet()) {
            if (e.getValue().isVisible()) return e.getKey();
        }
        return null;
    }

    public void afficherPanneau(String cle) {
        JComponent panneau = panneaux.get(cle);
        if (panneau instanceof Rafraichissable r) r.rafraichir();
        cardLayout.show(centre, cle);
    }

    private void demarrerHorloge() {
        horloge = new Thread(() -> {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
            while (!Thread.currentThread().isInterrupted()) {
                String h = LocalTime.now().format(fmt);
                SwingUtilities.invokeLater(() -> heureLabel.setText(h));
                try { Thread.sleep(1000); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });
        horloge.setDaemon(true);
        horloge.start();
    }
}
