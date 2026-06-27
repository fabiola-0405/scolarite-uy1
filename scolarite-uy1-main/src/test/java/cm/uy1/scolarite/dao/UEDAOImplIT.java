package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.dao.impl.UEDAOImpl;
import cm.uy1.scolarite.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UEDAOImplIT {

    static Connection conn;
    IUEDAO dao;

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
        dao = new UEDAOImpl(conn);
    }

    private UniteEnseignement nouvelleUE(String code, Niveau niveau, int semestre) {
        UniteEnseignement u = new UniteEnseignement();
        u.setCode(code);
        u.setIntitule("Intitulé " + code);
        u.setCredits(3);
        u.setFiliere(new Filiere(1, "ICT", "Informatique"));
        u.setNiveau(niveau);
        u.setSemestre(semestre);
        return u;
    }

    @Test
    void inserer_puisLireTous() throws Exception {
        dao.inserer(nouvelleUE("ICT308", Niveau.L3, 2));
        assertEquals(1, dao.lireTous().size());
    }

    @Test
    void lireParFiliereNiveau_filtreCorrectement() throws Exception {
        dao.inserer(nouvelleUE("ICT308", Niveau.L3, 2));
        dao.inserer(nouvelleUE("ICT201", Niveau.L2, 1));
        List<UniteEnseignement> res = dao.lireParFiliereNiveau(1, Niveau.L3);
        assertEquals(1, res.size());
        assertEquals("ICT308", res.get(0).getCode());
    }
}
