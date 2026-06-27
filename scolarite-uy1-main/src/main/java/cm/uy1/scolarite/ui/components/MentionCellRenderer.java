package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.Mention;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class MentionCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column);
        Mention m = (Mention) value;
        label.setText(m != null ? m.getLibelle() : "—");
        label.setHorizontalAlignment(CENTER);
        return label;
    }
}
