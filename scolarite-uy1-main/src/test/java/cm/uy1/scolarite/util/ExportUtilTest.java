package cm.uy1.scolarite.util;

import cm.uy1.scolarite.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExportUtilTest {

    private Note noteComplete() {
        Etudiant e = new Etudiant();
        e.setMatricule("19B0001"); e.setNom("MBARGA"); e.setPrenom("Alain");
        e.setFiliere(new Filiere(1, "ICT", "Informatique")); e.setNiveau(Niveau.L3);
        UniteEnseignement u = new UniteEnseignement(); u.setCode("ICT308");
        AnneeAcademique a = new AnneeAcademique(1, "2025-2026");
        Note n = new Note();
        n.setEtudiant(e); n.setUe(u); n.setAnnee(a);
        n.setNoteCC(14.5); n.setNoteExamen(16.0); n.setMoyenne(15.55);
        n.setMention(Mention.BIEN); n.setStatut(Statut.ADMIS);
        return n;
    }

    @Test
    void ligneCsv_contientLesChampsSeparesParPointVirgule() {
        String ligne = ExportUtil.ligneCsv(noteComplete());
        String[] champs = ligne.split(";");
        assertEquals("19B0001", champs[0]);
        assertEquals("MBARGA", champs[1]);
        assertEquals("ICT308", champs[5]);
        assertTrue(ligne.contains("15.55"));
        assertTrue(ligne.contains("Admis"));
    }

    @Test
    void ligneCsv_noteNonSaisie_afficheVide() {
        Note n = noteComplete();
        n.setNoteCC(null);
        n.setNoteExamen(null);
        String ligne = ExportUtil.ligneCsv(n);
        assertNotNull(ligne);
        assertTrue(ligne.startsWith("19B0001;"));
    }
}
