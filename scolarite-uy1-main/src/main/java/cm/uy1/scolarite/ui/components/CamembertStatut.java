package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.service.StatistiquesUE;
import cm.uy1.scolarite.ui.theme.AppTheme;
import cm.uy1.scolarite.ui.theme.ColorPalette;

import javax.swing.*;
import java.awt.*;

/**
 * Anneau (donut) de répartition des statuts (Admis / Rattrapage / Ajourné), dessiné à la
 * main. Le total figure au centre ; la légende est posée sous l'anneau. Style Material.
 */
public class CamembertStatut extends JPanel {

    private StatistiquesUE stats = new StatistiquesUE();

    public CamembertStatut() {
        setOpaque(false);
        setPreferredSize(new Dimension(AppTheme.px(300), AppTheme.px(280)));
    }

    public void setStatistiques(StatistiquesUE stats) {
        this.stats = stats != null ? stats : new StatistiquesUE();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(AppTheme.police(Font.PLAIN, 13f));

        int total = stats.getTotal();
        int taille = Math.min(Math.min(getWidth(), getHeight() - AppTheme.px(40)), AppTheme.px(220));
        int x = (getWidth() - taille) / 2;
        int y = AppTheme.px(8);
        int epaisseur = Math.max(AppTheme.px(28), taille / 6);

        if (total == 0) {
            g2.setColor(ColorPalette.BORDER);
            g2.setStroke(new BasicStroke(epaisseur, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            g2.drawOval(x + epaisseur / 2, y + epaisseur / 2, taille - epaisseur, taille - epaisseur);
            g2.setColor(ColorPalette.TEXT_MUTED);
            String msg = "Aucune note saisie";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, x + (taille - fm.stringWidth(msg)) / 2, y + taille / 2);
            g2.dispose();
            return;
        }

        int[] valeurs = {stats.getNbAdmis(), stats.getNbRattrapage(), stats.getNbAjourne()};
        Color[] couleurs = {ColorPalette.ADMIS, ColorPalette.RATTRAPAGE, ColorPalette.AJOURNE};
        String[] libelles = {"Admis", "Rattrapage", "Ajourné"};

        // Segments dessinés comme arcs épais (anneau)
        g2.setStroke(new BasicStroke(epaisseur, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        int ax = x + epaisseur / 2, ay = y + epaisseur / 2, ad = taille - epaisseur;
        double depart = 90;
        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i] == 0) continue;
            double angle = 360.0 * valeurs[i] / total;
            g2.setColor(couleurs[i]);
            g2.drawArc(ax, ay, ad, ad, (int) Math.round(depart), (int) Math.round(-angle));
            depart -= angle;
        }

        // Total + libellé empilés au centre de l'anneau
        int cy = y + taille / 2;
        g2.setColor(ColorPalette.TEXT_PRIMARY);
        g2.setFont(AppTheme.police(Font.BOLD, 28f));
        String tot = String.valueOf(total);
        FontMetrics fmTot = g2.getFontMetrics();
        g2.drawString(tot, x + (taille - fmTot.stringWidth(tot)) / 2, cy);
        g2.setColor(ColorPalette.TEXT_MUTED);
        g2.setFont(AppTheme.police(Font.PLAIN, 11f));
        String lbl = "NOTES";
        FontMetrics fmL = g2.getFontMetrics();
        g2.drawString(lbl, x + (taille - fmL.stringWidth(lbl)) / 2, cy + fmL.getAscent() + AppTheme.px(4));

        // Légende centrée sous l'anneau
        g2.setFont(AppTheme.police(Font.PLAIN, 13f));
        FontMetrics fm = g2.getFontMetrics();
        String[] txt = new String[valeurs.length];
        int largeurTotale = 0;
        for (int i = 0; i < valeurs.length; i++) {
            txt[i] = libelles[i] + " (" + valeurs[i] + ")";
            largeurTotale += 14 + 6 + fm.stringWidth(txt[i]) + 20;
        }
        int lx = (getWidth() - largeurTotale) / 2;
        int ly = y + taille + 26;
        for (int i = 0; i < valeurs.length; i++) {
            g2.setColor(couleurs[i]);
            g2.fillRoundRect(lx, ly - 10, 12, 12, 4, 4);
            g2.setColor(ColorPalette.TEXT_PRIMARY);
            g2.drawString(txt[i], lx + 18, ly);
            lx += 18 + fm.stringWidth(txt[i]) + 20;
        }
        g2.dispose();
    }
}
