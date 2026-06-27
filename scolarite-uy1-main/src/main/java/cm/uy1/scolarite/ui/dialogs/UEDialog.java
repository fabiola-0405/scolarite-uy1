package cm.uy1.scolarite.ui.dialogs;

import cm.uy1.scolarite.model.*;
import cm.uy1.scolarite.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UEDialog extends JDialog {

    private final JTextField code = new JTextField(16);
    private final JTextField intitule = new JTextField(16);
    private final JSpinner credits = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));
    private final JComboBox<Filiere> filiere;
    private final JComboBox<Niveau> niveau = new JComboBox<>(Niveau.values());
    private final JComboBox<Integer> semestre = new JComboBox<>(new Integer[]{1, 2});
    private UniteEnseignement resultat;

    public UEDialog(Frame parent, UniteEnseignement existant, List<Filiere> filieres) {
        super(parent, existant == null ? "Nouvelle UE" : "Modifier l'UE", true);
        this.filiere = new JComboBox<>(filieres.toArray(new Filiere[0]));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;
        ajouterLigne(form, c, y++, "Code :", code);
        ajouterLigne(form, c, y++, "Intitulé :", intitule);
        ajouterLigne(form, c, y++, "Crédits :", credits);
        ajouterLigne(form, c, y++, "Filière :", filiere);
        ajouterLigne(form, c, y++, "Niveau :", niveau);
        ajouterLigne(form, c, y++, "Semestre :", semestre);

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

    private void remplir(UniteEnseignement u) {
        code.setText(u.getCode());
        intitule.setText(u.getIntitule());
        credits.setValue(u.getCredits());
        niveau.setSelectedItem(u.getNiveau());
        semestre.setSelectedItem(u.getSemestre());
        for (int i = 0; i < filiere.getItemCount(); i++) {
            if (filiere.getItemAt(i).getId() == u.getFiliere().getId()) filiere.setSelectedIndex(i);
        }
    }

    private void valider(UniteEnseignement existant) {
        try {
            UniteEnseignement u = existant != null ? existant : new UniteEnseignement();
            u.setCode(ValidationUtil.validerObligatoire(code.getText(), "Le code"));
            u.setIntitule(ValidationUtil.validerObligatoire(intitule.getText(), "L'intitulé"));
            u.setCredits((Integer) credits.getValue());
            if (filiere.getSelectedItem() == null) {
                throw new IllegalArgumentException(
                    "Aucune filière disponible. Créez-en une dans l'écran « Référentiel ».");
            }
            u.setFiliere((Filiere) filiere.getSelectedItem());
            u.setNiveau((Niveau) niveau.getSelectedItem());
            u.setSemestre((Integer) semestre.getSelectedItem());
            resultat = u;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public UniteEnseignement showDialog() { setVisible(true); return resultat; }
}
