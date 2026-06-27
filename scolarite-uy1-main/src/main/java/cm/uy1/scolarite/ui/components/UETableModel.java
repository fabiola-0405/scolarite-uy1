package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.UniteEnseignement;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class UETableModel extends AbstractTableModel {

    private final String[] colonnes = {"Code", "Intitulé", "Crédits", "Filière", "Niveau", "Semestre"};
    private List<UniteEnseignement> ues;

    public UETableModel(List<UniteEnseignement> ues) {
        this.ues = new ArrayList<>(ues);
    }

    public void setUEs(List<UniteEnseignement> liste) {
        this.ues = new ArrayList<>(liste);
        fireTableDataChanged();
    }

    public UniteEnseignement getUEAt(int row) { return ues.get(row); }

    @Override public int getRowCount() { return ues.size(); }
    @Override public int getColumnCount() { return colonnes.length; }
    @Override public String getColumnName(int c) { return colonnes[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int row, int col) {
        UniteEnseignement u = ues.get(row);
        return switch (col) {
            case 0 -> u.getCode();
            case 1 -> u.getIntitule();
            case 2 -> u.getCredits();
            case 3 -> u.getFiliere() != null ? u.getFiliere().getCode() : "";
            case 4 -> u.getNiveau() != null ? u.getNiveau().getLibelle() : "";
            case 5 -> "S" + u.getSemestre();
            default -> "";
        };
    }
}
