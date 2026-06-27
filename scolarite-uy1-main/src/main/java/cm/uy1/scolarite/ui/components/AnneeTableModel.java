package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.AnneeAcademique;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class AnneeTableModel extends AbstractTableModel {

    private final String[] colonnes = {"Année académique"};
    private List<AnneeAcademique> annees;

    public AnneeTableModel(List<AnneeAcademique> annees) {
        this.annees = new ArrayList<>(annees);
    }

    public void setAnnees(List<AnneeAcademique> liste) {
        this.annees = new ArrayList<>(liste);
        fireTableDataChanged();
    }

    public AnneeAcademique getAnneeAt(int row) { return annees.get(row); }

    @Override public int getRowCount() { return annees.size(); }
    @Override public int getColumnCount() { return colonnes.length; }
    @Override public String getColumnName(int c) { return colonnes[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int row, int col) {
        return annees.get(row).getLibelle();
    }
}
