package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.Etudiant;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class EtudiantTableModel extends AbstractTableModel {

    private final String[] colonnes = {"Matricule", "Nom", "Prénom", "Filière", "Niveau"};
    private List<Etudiant> etudiants;

    public EtudiantTableModel(List<Etudiant> etudiants) {
        this.etudiants = new ArrayList<>(etudiants);
    }

    public void setEtudiants(List<Etudiant> liste) {
        this.etudiants = new ArrayList<>(liste);
        fireTableDataChanged();
    }

    public Etudiant getEtudiantAt(int row) { return etudiants.get(row); }

    @Override public int getRowCount() { return etudiants.size(); }
    @Override public int getColumnCount() { return colonnes.length; }
    @Override public String getColumnName(int c) { return colonnes[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int row, int col) {
        Etudiant e = etudiants.get(row);
        return switch (col) {
            case 0 -> e.getMatricule();
            case 1 -> e.getNom();
            case 2 -> e.getPrenom();
            case 3 -> e.getFiliere() != null ? e.getFiliere().getCode() : "";
            case 4 -> e.getNiveau() != null ? e.getNiveau().getLibelle() : "";
            default -> "";
        };
    }
}
