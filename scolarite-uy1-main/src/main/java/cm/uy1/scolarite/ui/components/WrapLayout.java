package cm.uy1.scolarite.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Variante de {@link FlowLayout} qui calcule correctement sa hauteur préférée lorsqu'elle
 * passe à la ligne. {@code FlowLayout} suppose une seule rangée, ce qui fait chevaucher une
 * barre d'outils trop large avec le contenu en dessous (visible aux fortes échelles HiDPI).
 * Cette implémentation renvoie la hauteur réelle sur plusieurs rangées.
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

    @Override public Dimension preferredLayoutSize(Container target) { return layoutSize(target, true); }
    @Override public Dimension minimumLayoutSize(Container target) {
        Dimension d = layoutSize(target, false);
        d.width -= (getHgap() + 1);
        return d;
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int largeurCible = target.getWidth();
            if (largeurCible == 0) {
                Container c = target;
                while (c.getWidth() == 0 && c.getParent() != null) c = c.getParent();
                largeurCible = c.getWidth();
                if (largeurCible == 0) largeurCible = Integer.MAX_VALUE;
            }

            int hgap = getHgap();
            int vgap = getvgap();
            Insets insets = target.getInsets();
            int largeurMax = largeurCible - (insets.left + insets.right + hgap * 2);

            Dimension dim = new Dimension(0, 0);
            int largeurRangee = 0, hauteurRangee = 0;

            for (int i = 0; i < target.getComponentCount(); i++) {
                Component m = target.getComponent(i);
                if (!m.isVisible()) continue;
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                if (largeurRangee + d.width > largeurMax && largeurRangee > 0) {
                    ajouter(dim, largeurRangee, hauteurRangee);
                    largeurRangee = 0;
                    hauteurRangee = 0;
                }
                if (largeurRangee != 0) largeurRangee += hgap;
                largeurRangee += d.width;
                hauteurRangee = Math.max(hauteurRangee, d.height);
            }
            ajouter(dim, largeurRangee, hauteurRangee);

            dim.width += insets.left + insets.right + hgap * 2;
            dim.height += insets.top + insets.bottom + vgap * 2;

            Container scroll = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
            if (scroll != null && target.isValid()) dim.width -= (hgap + 1);
            return dim;
        }
    }

    private int getvgap() { return getVgap(); }

    private void ajouter(Dimension dim, int largeurRangee, int hauteurRangee) {
        dim.width = Math.max(dim.width, largeurRangee);
        dim.height += (dim.height > 0 ? getVgap() : 0) + hauteurRangee;
    }
}
