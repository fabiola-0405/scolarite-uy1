package cm.uy1.scolarite.ui.dialogs;

import cm.uy1.scolarite.model.Note;
import cm.uy1.scolarite.model.Statut;
import cm.uy1.scolarite.service.NoteService;
import cm.uy1.scolarite.util.ValidationUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class NoteDialog extends JDialog {

    private final NoteService noteService;
    private final JTextField champCC = new JTextField(8);
    private final JTextField champExamen = new JTextField(8);
    private final JLabel labelMoyenne = new JLabel("—");
    private final JLabel labelMention = new JLabel("—");
    private final JLabel labelStatut = new JLabel("—");
    private final Note note;
    private boolean enregistre = false;

    public NoteDialog(Frame parent, Note note, NoteService noteService) {
        super(parent, "Saisie des notes — " + note.getEtudiant().getNomComplet(), true);
        this.note = note;
        this.noteService = noteService;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        JLabel entete = new JLabel(note.getUe().getCode() + " — " + note.getUe().getIntitule()
            + "  ·  " + note.getAnnee().getLibelle()
            + "  ·  Session " + note.getSession().getLibelle());
        entete.setFont(entete.getFont().deriveFont(Font.PLAIN, 12f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; form.add(entete, c);
        c.gridwidth = 1;

        ligne(form, c, 1, "Note CC (/20) :", champCC);
        ligne(form, c, 2, "Note Examen (/20) :", champExamen);
        ligne(form, c, 3, "Moyenne :", labelMoyenne);
        ligne(form, c, 4, "Mention :", labelMention);
        ligne(form, c, 5, "Statut :", labelStatut);

        if (note.getNoteCC() != null) champCC.setText(String.valueOf(note.getNoteCC()));
        if (note.getNoteExamen() != null) champExamen.setText(String.valueOf(note.getNoteExamen()));

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { recalculer(); }
            public void removeUpdate(DocumentEvent e)  { recalculer(); }
            public void changedUpdate(DocumentEvent e) { recalculer(); }
        };
        champCC.getDocument().addDocumentListener(dl);
        champExamen.getDocument().addDocumentListener(dl);
        recalculer();

        JButton annuler = new JButton("Annuler");
        annuler.addActionListener(e -> dispose());
        JButton enregistrer = new JButton("Enregistrer");
        enregistrer.addActionListener(e -> valider());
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
        c.gridx = 0; c.gridy = y; p.add(new JLabel(label), c);
        c.gridx = 1; p.add(champ, c);
    }

    private void recalculer() {
        try {
            double cc = Double.parseDouble(champCC.getText().trim().replace(',', '.'));
            double ex = Double.parseDouble(champExamen.getText().trim().replace(',', '.'));
            double moy = noteService.calculerMoyenne(cc, ex);
            Statut s = noteService.determinerStatut(moy);
            labelMoyenne.setText(String.format("%.2f / 20", moy));
            labelMention.setText(noteService.determinerMention(moy).getLibelle());
            labelStatut.setText(s.getLibelle());
            labelStatut.setForeground(Color.decode(s.getCouleurHex()));
        } catch (NumberFormatException ex) {
            labelMoyenne.setText("—");
            labelMention.setText("—");
            labelStatut.setText("—");
            labelStatut.setForeground(Color.BLACK);
        }
    }

    private void valider() {
        try {
            double cc = ValidationUtil.validerNote(champCC.getText(), "Note CC");
            double ex = ValidationUtil.validerNote(champExamen.getText(), "Note Examen");
            note.setNoteCC(cc);
            note.setNoteExamen(ex);
            noteService.traiterNote(note);
            enregistre = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public Note showDialog() {
        setVisible(true);
        return enregistre ? note : null;
    }
}
