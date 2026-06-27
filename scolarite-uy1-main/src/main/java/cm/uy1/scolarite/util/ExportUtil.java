package cm.uy1.scolarite.util;

import cm.uy1.scolarite.model.Note;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public final class ExportUtil {

    private static final String ENTETE =
        "Matricule;Nom;Prénom;Filière;Niveau;UE;Année;CC;Examen;Moyenne;Mention;Statut";

    private ExportUtil() {}

    public static void exporterCSV(List<Note> notes, File fichier) throws IOException {
        try (PrintWriter w = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            w.println(ENTETE);
            for (Note n : notes) w.println(ligneCsv(n));
        }
    }

    public static String ligneCsv(Note n) {
        return String.join(";",
            n.getEtudiant().getMatricule(),
            n.getEtudiant().getNom(),
            n.getEtudiant().getPrenom(),
            n.getEtudiant().getFiliere() != null ? n.getEtudiant().getFiliere().getCode() : "",
            n.getEtudiant().getNiveau() != null ? n.getEtudiant().getNiveau().getLibelle() : "",
            n.getUe().getCode(),
            n.getAnnee().getLibelle(),
            n.getNoteCC() != null ? String.format(Locale.ROOT, "%.2f", n.getNoteCC()) : "",
            n.getNoteExamen() != null ? String.format(Locale.ROOT, "%.2f", n.getNoteExamen()) : "",
            n.isSaisieComplete() ? String.format(Locale.ROOT, "%.2f", n.getMoyenne()) : "",
            n.getMention() != null ? n.getMention().getLibelle() : "",
            n.getStatut() != null ? n.getStatut().getLibelle() : "");
    }
}
