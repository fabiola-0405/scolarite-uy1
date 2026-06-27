package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.dao.impl.EtudiantDAOImpl;
import cm.uy1.scolarite.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration du DAO étudiant contre la base MySQL de test (docker compose, port 3307).
 */
class EtudiantDAOImplIT {

    static Connection conn;
    IEtudiantDAO dao;

    @BeforeAll
    static void ouvrir() throws Exception {
        conn = TestDatabase.connexion();
    }

    @BeforeEach
    void seed() throws Exception {
        TestDatabase.nettoyer();
        try (Statement st = conn.createStatement()) {
            st.execute("INSERT INTO filieres (id, code, intitule) VALUES (1, 'ICT', 'Informatique')");
        }
        dao = new EtudiantDAOImpl(conn);
    }

    private Etudiant nouvelEtudiant(String matricule) {
        Etudiant e = new Etudiant();
        e.setMatricule(matricule);
        e.setNom("MBARGA");
        e.setPrenom("Alain");
        e.setFiliere(new Filiere(1, "ICT", "Informatique"));
        e.setNiveau(Niveau.L3);
        return e;
    }

    @Test
    void inserer_puisLireParId_retrouveLEtudiant() throws Exception {
        Etudiant e = nouvelEtudiant("19B0001");
        dao.inserer(e);
        assertTrue(e.getId() > 0, "l'id généré doit être renseigné");

        Etudiant lu = dao.lireParId(e.getId());
        assertEquals("19B0001", lu.getMatricule());
        assertEquals("MBARGA", lu.getNom());
        assertEquals(Niveau.L3, lu.getNiveau());
        assertEquals("ICT", lu.getFiliere().getCode());
    }

    @Test
    void inserer_matriculeDuplique_leveDAOExceptionDuplicate() throws Exception {
        dao.inserer(nouvelEtudiant("19B0001"));
        DAOException ex = assertThrows(DAOException.class,
            () -> dao.inserer(nouvelEtudiant("19B0001")));
        assertTrue(ex.isDuplicateKey());
    }

    @Test
    void rechercher_filtreParNom() throws Exception {
        dao.inserer(nouvelEtudiant("19B0001"));
        List<Etudiant> res = dao.rechercher("MBARG");
        assertEquals(1, res.size());
    }

    @Test
    void supprimer_retireLEtudiant() throws Exception {
        Etudiant e = nouvelEtudiant("19B0001");
        dao.inserer(e);
        dao.supprimer(e.getId());
        assertNull(dao.lireParId(e.getId()));
    }
}
