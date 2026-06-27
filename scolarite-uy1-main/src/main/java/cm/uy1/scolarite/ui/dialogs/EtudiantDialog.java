package cm.uy1.scolarite.ui.dialogs;

import cm.uy1.scolarite.model.*;
import cm.uy1.scolarite.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class EtudiantDialog extends JDialog {

    private final JTextField matricule = new JTextField(16);
    private final JTextField nom = new JTextField(16);
    private final JTextField prenom = new JTextField(16);
    private final JComboBox<Filiere> filiere;
    private final JComboBox<Niveau> niveau = new JComboBox<>(Niveau.values());
    private final JTextField naissance = new JTextField(16); // AAAA-MM-JJ
    private Etudiant resultat;

    public EtudiantDialog(Frame parent, Etudiant existant, List<Filiere> filieres) {
        super(parent, existant == null ? "Nouvel étudiant" : "Modifier l'étudiant", true);
        this.filiere = new JComboBox<>(filieres.toArray(new Filiere[0]));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;
        ajouterLigne(form, c, y++, "Matricule :", matricule);
        ajouterLigne(form, c, y++, "Nom :", nom);
        ajouterLigne(form, c, y++, "Prénom :", prenom);
        ajouterLigne(form, c, y++, "Filière :", filiere);
        ajouterLigne(form, c, y++, "Niveau :", niveau);
        ajouterLigne(form, c, y++, "Naissance (AAAA-MM-JJ) :", naissance);

        if (existant != null) remplir(existant);

        JButton annuler = new JButton("Annuler");
        annuler.addActionListener(e -> { resultat = null; dispose(); });
        JButton enregistrer = new JButton("Enregistrer");
        enregistrer.addActionListener(e -> valider(existant));
        getRootPane().setDefaultButton(enregistrer);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(annuler);
        boutons.add(enregistrer);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    private void ajouterLigne(JPanel p, GridBagConstraints c, int y, String label, JComponent champ) {
        c.gridx = 0; c.gridy = y; c.weightx = 0; p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; p.add(champ, c);
    }

    private void remplir(Etudiant e) {
        matricule.setText(e.getMatricule());
        nom.setText(e.getNom());
        prenom.setText(e.getPrenom());
        niveau.setSelectedItem(e.getNiveau());
        if (e.getDateNaissance() != null) naissance.setText(e.getDateNaissance().toString());
        if (e.getFiliere() != null) {
            for (int i = 0; i < filiere.getItemCount(); i++) {
                if (filiere.getItemAt(i).getId() == e.getFiliere().getId()) filiere.setSelectedIndex(i);
            }
        }
    }

    private void valider(Etudiant existant) {
        try {
            Etudiant e = existant != null ? existant : new Etudiant();
            e.setMatricule(ValidationUtil.validerMatricule(matricule.getText()));
            e.setNom(ValidationUtil.validerObligatoire(nom.getText(), "Le nom"));
            e.setPrenom(ValidationUtil.validerObligatoire(prenom.getText(), "Le prénom"));
            if (filiere.getSelectedItem() == null) {
                throw new IllegalArgumentException(
                    "Aucune filière disponible. Créez-en une dans l'écran « Référentiel ».");
            }
            e.setFiliere((Filiere) filiere.getSelectedItem());
            e.setNiveau((Niveau) niveau.getSelectedItem());
            String dn = naissance.getText().trim();
            e.setDateNaissance(dn.isEmpty() ? null : LocalDate.parse(dn));
            resultat = e;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                JOptionPane.ERROR_MESSAGE);
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date invalide. Format attendu : AAAA-MM-JJ.",
                "Saisie invalide", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Etudiant showDialog() { setVisible(true); return resultat; }
}
