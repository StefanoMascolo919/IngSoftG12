package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per ValidatoreEmail (RF01, RF09).
 */
public class ValidatoreEmailTest {

    @Test
    void testNormalizzaEValidaEmailCorretta() throws ValidazioneException {
        assertEquals("mario.rossi@unisa.it", ValidatoreEmail.normalizzaEValida("  Mario.Rossi@UNISA.IT  "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "senza-chiocciola.it", "nome@dominio", "@unisa.it", "mario rossi@unisa.it", "a@@b.it"})
    void testNormalizzaEValidaEmailNonValidaLanciaEccezione(String emailErrata) {
        assertThrows(ValidazioneException.class, () -> ValidatoreEmail.normalizzaEValida(emailErrata));
    }

    @Test
    void testNormalizzaEValidaNullENormalizzaSenzaEccezioni() {
        assertThrows(ValidazioneException.class, () -> ValidatoreEmail.normalizzaEValida(null));

        assertEquals("", ValidatoreEmail.normalizza(null));
        assertEquals("admin@unisa.it", ValidatoreEmail.normalizza("  Admin@Unisa.it "));
    }
}