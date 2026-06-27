package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.ui.theme.AppTheme;
import cm.uy1.scolarite.ui.theme.ColorPalette;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Barre latérale claire façon Gmail / Classroom : marque en tête, éléments de navigation
 * sous forme de lignes, l'élément actif mis en valeur par une pastille bleue arrondie.
 */
public class SidebarNav extends JPanel {

    private final Map<String, NavItem> items = new LinkedHashMap<>();
    private final Consumer<String> onNavigation;

    public SidebarNav(Consumer<String> onNavigation) {
        this.onNavigation = onNavigation;
        setBackground(ColorPalette.SIDEBAR_BG);
        setPreferredSize(new Dimension(AppTheme.px(248), 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, ColorPalette.BORDER),
            BorderFactory.createEmptyBorder(AppTheme.px(20), AppTheme.px(12),
                AppTheme.px(20), AppTheme.px(12))));

        add(construireMarque());
        add(Box.createVerticalStrut(AppTheme.px(18)));

        ajouterItem("dashboard",    "Tableau de bord");
        ajouterItem("etudiants",    "Étudiants");
        ajouterItem("ue",           "Unités d'enseignement");
        ajouterItem("notes",        "Notes");
        ajouterItem("statistiques", "Statistiques");
        ajouterItem("referentiel",  "Référentiel");

        selectionner("dashboard");
    }

    private JComponent construireMarque() {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, AppTheme.px(10), 0));
        ligne.setOpaque(false);
        ligne.setAlignmentX(LEFT_ALIGNMENT);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.px(48)));

        int d = AppTheme.px(34);
        JComponent logo = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ColorPalette.PRIMARY);
                g2.fillRoundRect(0, 0, d, d, AppTheme.px(12), AppTheme.px(12));
                g2.setColor(Color.WHITE);
                g2.setFont(AppTheme.police(Font.BOLD, 18f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("S", (d - fm.stringWidth("S")) / 2, (d + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(d, d); }
        };

        JLabel titre = new JLabel("Scolarité UY1");
        titre.setFont(AppTheme.police(Font.BOLD, 17f));
        titre.setForeground(ColorPalette.TEXT_PRIMARY);

        ligne.add(logo);
        ligne.add(titre);
        return ligne;
    }

    private void ajouterItem(String cle, String libelle) {
        NavItem item = new NavItem(libelle);
        item.addActionListener(e -> { selectionner(cle); onNavigation.accept(cle); });
        items.put(cle, item);
        add(item);
        add(Box.createVerticalStrut(AppTheme.px(4)));
    }

    private void selectionner(String cle) {
        items.forEach((k, it) -> it.setActif(k.equals(cle)));
    }

    /** Ligne de navigation : pastille arrondie bleue si active, grise au survol. */
    private static final class NavItem extends JButton {
        private boolean actif = false;
        private boolean survol = false;

        NavItem(String texte) {
            super(texte);
            setHorizontalAlignment(SwingConstants.LEFT);
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.px(44)));
            setPreferredSize(new Dimension(AppTheme.px(224), AppTheme.px(44)));
            setFont(AppTheme.police(Font.PLAIN, 14f));
            setForeground(ColorPalette.TEXT_PRIMARY);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(0, AppTheme.px(18), 0, AppTheme.px(14)));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { survol = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { survol = false; repaint(); }
            });
        }

        void setActif(boolean actif) {
            this.actif = actif;
            setForeground(actif ? ColorPalette.PRIMARY : ColorPalette.TEXT_PRIMARY);
            setFont(AppTheme.police(actif ? Font.BOLD : Font.PLAIN, 14f));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (actif || survol) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(actif ? ColorPalette.PRIMARY_SOFT : ColorPalette.HOVER);
                int arc = AppTheme.px(22);
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, arc, arc);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
