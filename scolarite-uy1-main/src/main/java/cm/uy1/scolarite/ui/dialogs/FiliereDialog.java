package cm.uy1.scolarite.ui.dialogs;

import cm.uy1.scolarite.model.Filiere;
import cm.uy1.scolarite.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class FiliereDialog extends JDialog {

    private final JTextField code = new JTextField(12);
    private final JTextField intitule = new JTextField(20);
    private Filiere resultat;

    public FiliereDialog(Frame parent, Filiere existant) {
        super(parent, existant == null ? "Nouvelle filière" : "Modifier la filière", true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        ligne(form, c, 0, "Code :", code);
        ligne(form, c, 1, "Intitulé :", intitule);

        if (existant != null) {
            code.setText(existant.getCode());
            intitule.setText(existant.getIntitule());
        }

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

    private void ligne(JPanel p, GridBagConstraints c, int y, String label, JComponent champ) {
        c.gridx = 0; c.gridy = y; c.weightx = 0; p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; p.add(champ, c);
    }

    private void valider(Filiere existant) {
        try {
            Filiere f = existant != null ? existant : new Filiere();
            f.setCode(ValidationUtil.validerObligatoire(code.getText(), "Le code"));
            f.setIntitule(ValidationUtil.validerObligatoire(intitule.getText(), "L'intitulé"));
            resultat = f;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public Filiere showDialog() { setVisible(true); return resultat; }
}
