package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.ui.theme.AppTheme;
import cm.uy1.scolarite.ui.theme.ColorPalette;

import javax.swing.*;
import java.awt.*;

/**
 * Carte de statistique façon Material : surface blanche élevée, métrique en vedette
 * colorée par l'accent, libellé discret en capitales espacées.
 */
public class StatCard extends RoundedPanel {
    private final JLabel valeurLabel;

    public StatCard(String valeur, String libelle, Color accent) {
        super(16);
        setBackground(ColorPalette.BG_CARD);
        setLayout(new BorderLayout(0, AppTheme.px(8)));
        setBorder(BorderFactory.createEmptyBorder(
            AppTheme.px(20), AppTheme.px(22), AppTheme.px(22), AppTheme.px(22)));

        // Pastille de couleur (repère discret du domaine)
        JPanel pastille = new JPanel();
        pastille.setOpaque(false);
        JComponent dot = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 0, AppTheme.px(10), AppTheme.px(10));
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() {
                return new Dimension(AppTheme.px(10), AppTheme.px(10));
            }
        };
        pastille.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pastille.add(dot);
        add(pastille, BorderLayout.NORTH);

        valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(AppTheme.police(Font.BOLD, 32f));
        valeurLabel.setForeground(accent);

        JLabel libelleLabel = new JLabel(libelle.toUpperCase());
        libelleLabel.setFont(AppTheme.police(Font.PLAIN, 11f));
        libelleLabel.setForeground(ColorPalette.TEXT_MUTED);

        JPanel centre = new JPanel();
        centre.setOpaque(false);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));
        valeurLabel.setAlignmentX(LEFT_ALIGNMENT);
        libelleLabel.setAlignmentX(LEFT_ALIGNMENT);
        centre.add(valeurLabel);
        centre.add(Box.createVerticalStrut(AppTheme.px(2)));
        centre.add(libelleLabel);
        add(centre, BorderLayout.CENTER);
    }

    public void setValeur(String valeur) { valeurLabel.setText(valeur); }
}
