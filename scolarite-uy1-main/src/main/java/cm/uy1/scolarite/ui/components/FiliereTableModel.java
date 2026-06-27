package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.Filiere;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class FiliereTableModel extends AbstractTableModel {

    private final String[] colonnes = {"Code", "Intitulé"};
    private List<Filiere> filieres;

    public FiliereTableModel(List<Filiere> filieres) {
        this.filieres = new ArrayList<>(filieres);
    }

    public void setFilieres(List<Filiere> liste) {
        this.filieres = new ArrayList<>(liste);
        fireTableDataChanged();
    }

    public Filiere getFiliereAt(int row) { return filieres.get(row); }

    @Override public int getRowCount() { return filieres.size(); }
    @Override public int getColumnCount() { return colonnes.length; }
    @Override public String getColumnName(int c) { return colonnes[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int row, int col) {
        Filiere f = filieres.get(row);
        return switch (col) {
            case 0 -> f.getCode();
            case 1 -> f.getIntitule();
            default -> "";
        };
    }
}
