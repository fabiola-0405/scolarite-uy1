package cm.uy1.scolarite.ui.components;

import cm.uy1.scolarite.model.Mention;
import cm.uy1.scolarite.model.Note;
import cm.uy1.scolarite.model.Statut;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class NoteTableModel extends AbstractTableModel {

    private final String[] colonnes =
        {"Matricule", "Nom & Prénom", "CC", "Examen", "Moyenne", "Statut", "Mention"};
    private List<Note> notes = new ArrayList<>();

    public void setNotes(List<Note> liste) {
        this.notes = new ArrayList<>(liste);
        fireTableDataChanged();
    }

    public Note getNoteAt(int row) { return notes.get(row); }

    @Override public int getRowCount() { return notes.size(); }
    @Override public int getColumnCount() { return colonnes.length; }
    @Override public String getColumnName(int c) { return colonnes[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Class<?> getColumnClass(int col) {
        return switch (col) {
            case 5 -> Statut.class;
            case 6 -> Mention.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int col) {
        Note n = notes.get(row);
        return switch (col) {
            case 0 -> n.getEtudiant().getMatricule();
            case 1 -> n.getEtudiant().getNomComplet();
            case 2 -> n.getNoteCC() != null ? String.format("%.2f", n.getNoteCC()) : "—";
            case 3 -> n.getNoteExamen() != null ? String.format("%.2f", n.getNoteExamen()) : "—";
            case 4 -> n.isSaisieComplete() ? String.format("%.2f", n.getMoyenne()) : "—";
            case 5 -> n.getStatut();
            case 6 -> n.getMention();
            default -> "";
        };
    }
}
