package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.Statut;
import cm.uy1.scolarite.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StatutCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column);
        Statut statut = (Statut) value;
        if (statut == null) statut = Statut.EN_ATTENTE;
        label.setText(statut.getLibelle());
        label.setHorizontalAlignment(CENTER);
        label.setOpaque(true);
        label.setBackground(Color.decode(statut.getCouleurHex()));
        label.setForeground(Color.WHITE);
        label.setFont(AppTheme.police(Font.BOLD, 12f));
        label.setBorder(BorderFactory.createEmptyBorder(
            AppTheme.px(4), AppTheme.px(10), AppTheme.px(4), AppTheme.px(10)));
        return label;
    }
}
