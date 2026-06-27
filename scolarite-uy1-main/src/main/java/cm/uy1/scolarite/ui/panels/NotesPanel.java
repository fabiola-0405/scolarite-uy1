package cm.uy1.scolarite.ui.panels;

import cm.uy1.scolarite.dao.*;
import cm.uy1.scolarite.model.*;
import cm.uy1.scolarite.service.NoteService;
import cm.uy1.scolarite.ui.Rafraichissable;
import cm.uy1.scolarite.ui.components.*;
import cm.uy1.scolarite.ui.dialogs.NoteDialog;
import cm.uy1.scolarite.ui.dialogs.SelecteurEtudiant;
import cm.uy1.scolarite.ui.workers.ExportWorker;
import cm.uy1.scolarite.ui.workers.NoteLoader;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class NotesPanel extends JPanel implements Rafraichissable {

    private final INoteDAO noteDAO;
    private final IUEDAO ueDAO;
    private final IReferenceDAO referenceDAO;
    private final IEtudiantDAO etudiantDAO;
    private final NoteService noteService;

    private final JComboBox<AnneeAcademique> comboAnnee = new JComboBox<>();
    private final JComboBox<UniteEnseignement> comboUE = new JComboBox<>();
    private final JComboBox<Session> comboSession = new JComboBox<>(Session.values());
    private final JTextField recherche = new JTextField(18);
    private final NoteTableModel model = new NoteTableModel();
    private final JTable table = new JTable(model);
    private final TableRowSorter<NoteTableModel> sorter = new TableRowSorter<>(model);
    private final JProgressBar progress = new JProgressBar();
    private final JLabel resume = new JLabel(" ");
    private boolean rafraichissementEnCours = false;

    public NotesPanel(INoteDAO noteDAO, IUEDAO ueDAO, IReferenceDAO referenceDAO,
                      IEtudiantDAO etudiantDAO, NoteService noteService) {
        this.noteDAO = noteDAO;
        this.ueDAO = ueDAO;
        this.referenceDAO = referenceDAO;
        this.etudiantDAO = etudiantDAO;
        this.noteService = noteService;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        table.setRowSorter(sorter);
        table.setDefaultRenderer(Statut.class, new StatutCellRenderer());
        table.setDefaultRenderer(Mention.class, new MentionCellRenderer());

        add(construireBarre(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel sud = new JPanel(new BorderLayout());
        progress.setVisible(false);
        sud.add(resume, BorderLayout.WEST);
        sud.add(progress, BorderLayout.EAST);
        add(sud, BorderLayout.SOUTH);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) editerSelection();
            }
        });

        chargerReferences();
    }

    private JPanel construireBarre() {
        JPanel haut = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        haut.add(new JLabel("Année :"));   haut.add(comboAnnee);
        haut.add(new JLabel("UE :"));       haut.add(comboUE);
        haut.add(new JLabel("Session :"));  haut.add(comboSession);

        JButton ajouter = cm.uy1.scolarite.ui.theme.AppTheme.primaire(new JButton("+  Saisir une note"));
        ajouter.addActionListener(e -> ajouterNote());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> supprimerSelection());
        JButton exporter = new JButton("Export CSV");
        exporter.addActionListener(e -> exporter());
        haut.add(ajouter); haut.add(supprimer); haut.add(exporter);

        haut.add(new JLabel("Recherche :"));
        recherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrer(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
        });
        haut.add(recherche);

        comboAnnee.addActionListener(e -> rechargerNotes());
        comboUE.addActionListener(e -> rechargerNotes());
        comboSession.addActionListener(e -> rechargerNotes());
        return haut;
    }

    private void chargerReferences() {
        rafraichir();
    }

    /**
     * Recharge les combos Année / UE (de nouvelles entrées ont pu être créées dans les écrans
     * Référentiel ou UE) en préservant la sélection courante, puis recharge les notes.
     */
    @Override
    public void rafraichir() {
        try {
            rafraichissementEnCours = true;
            int anneeId = comboAnnee.getSelectedItem() instanceof AnneeAcademique a ? a.getId() : -1;
            int ueId = comboUE.getSelectedItem() instanceof UniteEnseignement u ? u.getId() : -1;

            comboAnnee.removeAllItems();
            for (AnneeAcademique a : referenceDAO.lireAnnees()) {
                comboAnnee.addItem(a);
                if (a.getId() == anneeId) comboAnnee.setSelectedItem(a);
            }
            comboUE.removeAllItems();
            for (UniteEnseignement u : ueDAO.lireTous()) {
                comboUE.addItem(u);
                if (u.getId() == ueId) comboUE.setSelectedItem(u);
            }
        } catch (DAOException ex) {
            afficherErreur(ex);
        } finally {
            rafraichissementEnCours = false;
        }
        rechargerNotes();
    }

    private void rechargerNotes() {
        if (rafraichissementEnCours) return;
        AnneeAcademique annee = (AnneeAcademique) comboAnnee.getSelectedItem();
        UniteEnseignement ue = (UniteEnseignement) comboUE.getSelectedItem();
        Session session = (Session) comboSession.getSelectedItem();
        if (annee == null || ue == null || session == null) { model.setNotes(List.of()); majResume(List.of()); return; }
        progress.setVisible(true);
        progress.setIndeterminate(true);
        new NoteLoader(noteDAO, ue.getId(), annee.getId(), session,
            liste -> { model.setNotes(liste); majResume(liste); progress.setVisible(false); },
            err   -> { afficherErreur(err); progress.setVisible(false); }
        ).execute();
    }

    private void filtrer() {
        String q = recherche.getText();
        sorter.setRowFilter(q.isBlank() ? null : RowFilter.regexFilter("(?i)" + q));
    }

    private void ajouterNote() {
        AnneeAcademique annee = (AnneeAcademique) comboAnnee.getSelectedItem();
        UniteEnseignement ue = (UniteEnseignement) comboUE.getSelectedItem();
        Session session = (Session) comboSession.getSelectedItem();
        if (ue == null || annee == null || session == null) {
            JOptionPane.showMessageDialog(this,
                "Sélectionnez d'abord une UE, une année et une session dans la barre du haut.\n"
                + "Créez-les au besoin dans les écrans « Unités d'enseignement » et « Référentiel ».",
                "Saisie impossible", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Etudiant choisi = SelecteurEtudiant.choisir(this, etudiantDAO, ue);
            if (choisi == null) return;
            Note note = noteDAO.lireUnique(choisi.getId(), ue.getId(), annee.getId(), session);
            boolean nouvelle = (note == null);
            if (nouvelle) {
                note = new Note();
                note.setEtudiant(choisi);
                note.setUe(ue);
                note.setAnnee(annee);
                note.setSession(session);
            }
            Note resultat = new NoteDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), note, noteService).showDialog();
            if (resultat == null) return;
            if (nouvelle) noteDAO.inserer(resultat); else noteDAO.mettreAJour(resultat);
            rechargerNotes();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void editerSelection() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        Note note = model.getNoteAt(row);
        try {
            Note resultat = new NoteDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), note, noteService).showDialog();
            if (resultat == null) return;
            noteDAO.mettreAJour(resultat);
            rechargerNotes();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void supprimerSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une note à supprimer.",
                "Aucune sélection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Note note = model.getNoteAt(table.convertRowIndexToModel(row));
        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer la note de " + note.getEtudiant().getNomComplet() + " ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        try {
            noteDAO.supprimer(note.getId());
            rechargerNotes();
        } catch (DAOException ex) {
            afficherErreur(ex);
        }
    }

    private void majResume(List<Note> notes) {
        long admis = notes.stream().filter(n -> n.getStatut() == Statut.ADMIS).count();
        long rattr = notes.stream().filter(n -> n.getStatut() == Statut.RATTRAPAGE).count();
        long ajour = notes.stream().filter(n -> n.getStatut() == Statut.AJOURNE).count();
        resume.setText(String.format(
            "  Total : %d   |   Admis : %d   |   Rattrapage : %d   |   Ajourné : %d",
            notes.size(), admis, rattr, ajour));
    }

    private void exporter() {
        if (model.getRowCount() == 0) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("notes_export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        List<Note> notes = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) notes.add(model.getNoteAt(i));
        progress.setVisible(true);
        progress.setIndeterminate(true);
        new ExportWorker(notes, chooser.getSelectedFile(), progress, this).execute();
    }

    private void afficherErreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
