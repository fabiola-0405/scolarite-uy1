package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.dao.impl.NoteDAOImpl;
import cm.uy1.scolarite.model.*;
import cm.uy1.scolarite.service.StatistiquesUE;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoteDAOImplIT {

    static Connection conn;
    INoteDAO dao;

    @BeforeAll
    static void ouvrir() throws Exception {
        conn = TestDatabase.connexion();
    }

    @BeforeEach
    void seed() throws Exception {
        TestDatabase.nettoyer();
        try (Statement st = conn.createStatement()) {
            st.execute("INSERT INTO annees_academiques (id, libelle) VALUES (1, '2025-2026')");
            st.execute("INSERT INTO filieres (id, code, intitule) VALUES (1, 'ICT', 'Informatique')");
            st.execute("INSERT INTO unites_enseignement (id, code, intitule, credits, filiere_id, niveau, semestre) "
                     + "VALUES (1, 'ICT308', 'Technologies Internet', 3, 1, 'L3', 2)");
            st.execute("INSERT INTO etudiants (id, matricule, nom, prenom, filiere_id, niveau) "
                     + "VALUES (1, '19B0001', 'MBARGA', 'Alain', 1, 'L3')");
            st.execute("INSERT INTO etudiants (id, matricule, nom, prenom, filiere_id, niveau) "
                     + "VALUES (2, '19B0002', 'OWONA', 'Pierre', 1, 'L3')");
        }
        dao = new NoteDAOImpl(conn);
    }

    private Note note(int etudiantId, double cc, double examen, double moyenne, Statut statut) {
        Note n = new Note();
        Etudiant e = new Etudiant(); e.setId(etudiantId);
        UniteEnseignement u = new UniteEnseignement(); u.setId(1);
        AnneeAcademique a = new AnneeAcademique(); a.setId(1);
        n.setEtudiant(e); n.setUe(u); n.setAnnee(a);
        n.setNoteCC(cc); n.setNoteExamen(examen);
        n.setMoyenne(moyenne); n.setStatut(statut); n.setMention(Mention.PASSABLE);
        n.setSession(Session.SESSION_NORMALE);
        return n;
    }

    @Test
    void inserer_puisLireParUE() throws Exception {
        dao.inserer(note(1, 14.5, 16.0, 15.55, Statut.ADMIS));
        List<Note> notes = dao.lireParUE(1, 1, Session.SESSION_NORMALE);
        assertEquals(1, notes.size());
        assertEquals("MBARGA", notes.get(0).getEtudiant().getNom());
        assertEquals(15.55, notes.get(0).getMoyenne(), 0.001);
    }

    @Test
    void getStatistiques_compteParStatut() throws Exception {
        dao.inserer(note(1, 14.5, 16.0, 15.55, Statut.ADMIS));
        dao.inserer(note(2, 5.0, 6.0, 5.70, Statut.AJOURNE));
        StatistiquesUE stats = dao.getStatistiques(1, 1, Session.SESSION_NORMALE);
        assertEquals(2, stats.getTotal());
        assertEquals(1, stats.getNbAdmis());
        assertEquals(1, stats.getNbAjourne());
        assertEquals(50.0, stats.getTauxAdmission(), 0.001);
    }

    @Test
    void lireUnique_contrainteUnicite() throws Exception {
        dao.inserer(note(1, 14.5, 16.0, 15.55, Statut.ADMIS));
        Note n = dao.lireUnique(1, 1, 1, Session.SESSION_NORMALE);
        assertNotNull(n);
        assertEquals(Statut.ADMIS, n.getStatut());
    }
}
