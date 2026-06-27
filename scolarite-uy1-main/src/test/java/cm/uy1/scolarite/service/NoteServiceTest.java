package cm.uy1.scolarite.service;

import cm.uy1.scolarite.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NoteServiceTest {

    private final NoteService service = new NoteService();

    @Test
    void calculerMoyenne_pondere30_70_etArrondit2Decimales() {
        // (14.50 * 0.30) + (16.00 * 0.70) = 4.35 + 11.20 = 15.55
        assertEquals(15.55, service.calculerMoyenne(14.50, 16.00), 0.001);
    }

    @Test
    void determinerStatut_seuils() {
        assertEquals(Statut.ADMIS,      service.determinerStatut(10.0));
        assertEquals(Statut.ADMIS,      service.determinerStatut(15.55));
        assertEquals(Statut.RATTRAPAGE, service.determinerStatut(9.99));
        assertEquals(Statut.RATTRAPAGE, service.determinerStatut(7.0));
        assertEquals(Statut.AJOURNE,    service.determinerStatut(6.99));
        assertEquals(Statut.AJOURNE,    service.determinerStatut(0.0));
    }

    @Test
    void determinerMention_seuils() {
        assertEquals(Mention.TRES_BIEN,   service.determinerMention(16.0));
        assertEquals(Mention.BIEN,        service.determinerMention(14.0));
        assertEquals(Mention.ASSEZ_BIEN,  service.determinerMention(12.0));
        assertEquals(Mention.PASSABLE,    service.determinerMention(10.0));
        assertEquals(Mention.INSUFFISANT, service.determinerMention(9.99));
    }

    @Test
    void traiterNote_saisieComplete_calculeTout() {
        Note n = new Note();
        n.setNoteCC(14.50);
        n.setNoteExamen(16.00);
        service.traiterNote(n);
        assertEquals(15.55, n.getMoyenne(), 0.001);
        assertEquals(Statut.ADMIS, n.getStatut());
        assertEquals(Mention.BIEN, n.getMention());
    }

    @Test
    void traiterNote_saisieIncomplete_statutEnAttente() {
        Note n = new Note();
        n.setNoteCC(14.50);   // examen null
        service.traiterNote(n);
        assertEquals(Statut.EN_ATTENTE, n.getStatut());
    }
}
