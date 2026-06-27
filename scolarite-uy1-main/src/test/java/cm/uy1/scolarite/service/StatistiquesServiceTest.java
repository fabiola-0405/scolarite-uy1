package cm.uy1.scolarite.service;

import cm.uy1.scolarite.dao.INoteDAO;
import cm.uy1.scolarite.model.Session;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {

    @Mock INoteDAO noteDAO;

    @Test
    void tauxAdmission_calculePourcentage() {
        StatistiquesUE stats = new StatistiquesUE();
        stats.setTotal(100);
        stats.setNbAdmis(85);
        assertEquals(85.0, stats.getTauxAdmission(), 0.001);
    }

    @Test
    void tauxAdmission_totalZero_retourneZero() {
        StatistiquesUE stats = new StatistiquesUE();
        assertEquals(0.0, stats.getTauxAdmission(), 0.001);
    }

    @Test
    void calculer_delegueAuDao() throws Exception {
        StatistiquesUE attendu = new StatistiquesUE();
        attendu.setTotal(10);
        when(noteDAO.getStatistiques(1, 1, Session.SESSION_NORMALE)).thenReturn(attendu);

        StatistiquesService service = new StatistiquesService(noteDAO);
        StatistiquesUE resultat = service.calculer(1, 1, Session.SESSION_NORMALE);

        assertEquals(10, resultat.getTotal());
    }
}
