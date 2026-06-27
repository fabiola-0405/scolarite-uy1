package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.ui.theme.AppTheme;

import javax.swing.JPanel;
import java.awt.*;

/**
 * Surface blanche à coins arrondis avec une ombre portée douce (élévation Material).
 * L'ombre est dessinée en plusieurs couches translucides pour un dégradé progressif.
 */
public class RoundedPanel extends JPanel {
    private final int radius;

    public RoundedPanel(int radius) {
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int shadow = AppTheme.px(8);
        int arc = AppTheme.px(radius);
        int w = getWidth(), h = getHeight();
        int cw = w - shadow, ch = h - shadow;

        // Ombre douce en couches
        for (int i = shadow; i > 0; i--) {
            float alpha = 0.05f * (shadow - i + 1) / shadow;
            g2.setColor(new Color(60, 64, 67, Math.round(alpha * 255)));
            g2.fillRoundRect(i / 2, i, cw, ch, arc, arc);
        }

        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, cw, ch, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
