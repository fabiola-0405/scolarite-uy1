package cm.uy1.scolarite.ui.dialogs;

import cm.uy1.scolarite.model.AnneeAcademique;
import cm.uy1.scolarite.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class AnneeDialog extends JDialog {

    private final JTextField libelle = new JTextField(12);
    private AnneeAcademique resultat;

    public AnneeDialog(Frame parent, AnneeAcademique existant) {
        super(parent, existant == null ? "Nouvelle année académique" : "Modifier l'année", true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        form.add(new JLabel("Libellé (AAAA-AAAA) :"), c);
        c.gridx = 1; c.weightx = 1; form.add(libelle, c);

        if (existant != null) libelle.setText(existant.getLibelle());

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

    private void valider(AnneeAcademique existant) {
        try {
            AnneeAcademique a = existant != null ? existant : new AnneeAcademique();
            a.setLibelle(ValidationUtil.validerAnnee(libelle.getText()));
            resultat = a;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public AnneeAcademique showDialog() { setVisible(true); return resultat; }
}
