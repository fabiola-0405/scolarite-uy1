package cm.uy1.scolarite.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void validerNote_valeurCorrecte_retourneDouble() {
        assertEquals(14.5, ValidationUtil.validerNote("14.5", "Note CC"), 0.001);
    }

    @Test
    void validerNote_accepteVirgule() {
        assertEquals(12.0, ValidationUtil.validerNote("12,0", "Note CC"), 0.001);
    }

    @Test
    void validerNote_horsIntervalle_leveException() {
        assertThrows(IllegalArgumentException.class,
            () -> ValidationUtil.validerNote("21", "Note CC"));
        assertThrows(IllegalArgumentException.class,
            () -> ValidationUtil.validerNote("-1", "Note CC"));
    }

    @Test
    void validerNote_nonNumerique_leveException() {
        assertThrows(IllegalArgumentException.class,
            () -> ValidationUtil.validerNote("abc", "Note CC"));
    }

    @Test
    void validerMatricule_vide_leveException() {
        assertThrows(IllegalArgumentException.class,
            () -> ValidationUtil.validerMatricule("  "));
    }

    @Test
    void validerObligatoire_null_leveException() {
        assertThrows(IllegalArgumentException.class,
            () -> ValidationUtil.validerObligatoire(null, "Nom"));
    }
}
