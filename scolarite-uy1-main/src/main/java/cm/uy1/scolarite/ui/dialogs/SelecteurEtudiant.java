package cm.uy1.scolarite.ui.dialogs;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IEtudiantDAO;
import cm.uy1.scolarite.model.Etudiant;
import cm.uy1.scolarite.model.UniteEnseignement;

import javax.swing.*;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Boîte de sélection d'un étudiant pour la saisie d'une note. Ne propose que les étudiants
 * de la même filière et du même niveau que l'UE concernée.
 */
public final class SelecteurEtudiant {

    private SelecteurEtudiant() {}

    public static Etudiant choisir(Component parent, IEtudiantDAO etudiantDAO,
                                   UniteEnseignement ue) throws DAOException {
        List<Etudiant> candidats = new ArrayList<>();
        for (Etudiant e : etudiantDAO.lireTous()) {
            boolean memeFiliere = e.getFiliere() != null && ue.getFiliere() != null
                && e.getFiliere().getId() == ue.getFiliere().getId();
            boolean memeNiveau = e.getNiveau() == ue.getNiveau();
            if (memeFiliere && memeNiveau) candidats.add(e);
        }
        if (candidats.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "Aucun étudiant de la filière « " + ue.getFiliere() + " » au niveau "
                + ue.getNiveau().getLibelle() + ".",
                "Sélection impossible", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        JComboBox<Etudiant> combo = new JComboBox<>(candidats.toArray(new Etudiant[0]));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof Etudiant et) {
                    setText(et.getMatricule() + " — " + et.getNomComplet());
                }
                return this;
            }
        });
        int choix = JOptionPane.showConfirmDialog(parent, combo, "Choisir un étudiant",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choix == JOptionPane.OK_OPTION ? (Etudiant) combo.getSelectedItem() : null;
    }
}
