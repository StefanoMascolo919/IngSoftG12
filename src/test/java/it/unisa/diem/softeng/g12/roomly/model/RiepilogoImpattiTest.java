package it.unisa.diem.softeng.g12.roomly.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per RiepilogoImpatti (RF01, RF03, RF14).
 */
class RiepilogoImpattiTest {

    @Test
    void testHasImpattiTutteLeCombinazioni() {
        RiepilogoImpatti nessuno = new RiepilogoImpatti(0, 0);
        RiepilogoImpatti soloPrenotazioni = new RiepilogoImpatti(2, 0);
        RiepilogoImpatti soloRichieste = new RiepilogoImpatti(0, 1);
        RiepilogoImpatti entrambi = new RiepilogoImpatti(3, 4);

        assertFalse(nessuno.hasImpatti());
        assertTrue(soloPrenotazioni.hasImpatti());
        assertTrue(soloRichieste.hasImpatti());
        assertTrue(entrambi.hasImpatti());

        assertEquals(3, entrambi.getPrenotazioniCoinvolte());
        assertEquals(4, entrambi.getRichiesteCoinvolte());
        assertTrue(entrambi.toString().contains("3"));
        assertTrue(entrambi.toString().contains("4"));
    }
}