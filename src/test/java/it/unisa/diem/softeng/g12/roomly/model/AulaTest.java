package it.unisa.diem.softeng.g12.roomly.model;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per Aula (RF03, RF14, STM02).
 */
class AulaTest {

    private Aula aula;
    private LocalDate dataRipristino;

    @BeforeEach
    void setUp() {
        aula = new Aula("F01", "Aula F1", "Edificio F", "Terra", 120, "Proiettore");
        dataRipristino = LocalDate.of(2026, 6, 15);
    }

    @Test
    void testStatoInizialeESetter() {
        // Post-condizione del costruttore: nasce sempre DISPONIBILE senza data di ripristino
        assertEquals("F01", aula.getCodiceIdentificativo());
        assertEquals(StatoAula.DISPONIBILE, aula.getStato());
        assertNull(aula.getDataRipristino());
        assertTrue(aula.isDisponibileInData(LocalDate.of(2026, 6, 10)));

        aula.setNome("Aula Magna");
        aula.setEdificio("Edificio E");
        aula.setPiano("Primo");
        aula.setCapienza(200);
        aula.setNoteDotazioni("LIM");

        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals("Primo", aula.getPiano());
        assertEquals(200, aula.getCapienza());
        assertEquals("LIM", aula.getNoteDotazioni());
    }

    @Test
    void testIndisponibilitaConDataRipristinoEValoriLimite() {
        aula.impostaNonDisponibile(dataRipristino);

        assertEquals(StatoAula.NON_DISPONIBILE, aula.getStato());
        assertEquals(dataRipristino, aula.getDataRipristino());

        // Boundary testing attorno a dataRipristino (RF14: disponibile dalla data di ripristino compresa)
        assertFalse(aula.isDisponibileInData(dataRipristino.minusDays(1))); // 1 giorno prima -> bloccata
        assertTrue(aula.isDisponibileInData(dataRipristino));               // giorno esatto -> disponibile
        assertTrue(aula.isDisponibileInData(dataRipristino.plusDays(1)));   // 1 giorno dopo -> disponibile
        assertFalse(aula.isDisponibileInData(null));                        // input speciale null
    }

    @Test
    void testIndisponibilitaATempoIndeterminatoERipristinoManuale() {
        aula.impostaNonDisponibile(null);

        assertEquals(StatoAula.NON_DISPONIBILE, aula.getStato());
        assertNull(aula.getDataRipristino());
        assertFalse(aula.isDisponibileInData(LocalDate.of(2030, 1, 1)));
        // Senza dataRipristino, l'aggiornamento automatico non deve mai scattare
        assertFalse(aula.aggiornaStatoSeScaduto(LocalDate.of(2030, 1, 1)));

        // Transizione manuale NON_DISPONIBILE -> DISPONIBILE
        aula.ripristinaDisponibilita();
        assertEquals(StatoAula.DISPONIBILE, aula.getStato());
        assertNull(aula.getDataRipristino());
    }

    @Test
    void testAggiornaStatoSeScadutoValoriLimite() {
        // Se è già disponibile, restituisce false
        assertFalse(aula.aggiornaStatoSeScaduto(dataRipristino));

        aula.impostaNonDisponibile(dataRipristino);

        // Prima della scadenza o data corrente null -> resta NON_DISPONIBILE
        assertFalse(aula.aggiornaStatoSeScaduto(null));
        assertFalse(aula.aggiornaStatoSeScaduto(dataRipristino.minusDays(1)));
        assertEquals(StatoAula.NON_DISPONIBILE, aula.getStato());

        // Il giorno esatto della scadenza -> torna DISPONIBILE e azzera dataRipristino
        assertTrue(aula.aggiornaStatoSeScaduto(dataRipristino));
        assertEquals(StatoAula.DISPONIBILE, aula.getStato());
        assertNull(aula.getDataRipristino());

        // Anche in una data strettamente successiva alla scadenza -> torna DISPONIBILE
        aula.impostaNonDisponibile(dataRipristino);
        assertTrue(aula.aggiornaStatoSeScaduto(dataRipristino.plusDays(1)));
        assertEquals(StatoAula.DISPONIBILE, aula.getStato());
        assertNull(aula.getDataRipristino());
    }

    @Test
    void testEqualsHashCodeEToString() {
        Aula stessoCodice = new Aula("F01", "Altro Nome", "Edificio X", "2", 50, "");
        Aula codiceDiverso = new Aula("F02", "Aula F1", "Edificio F", "Terra", 120, "Proiettore");

        assertEquals(aula, aula);
        assertEquals(aula, stessoCodice);
        assertEquals(aula.hashCode(), stessoCodice.hashCode());
        assertNotEquals(aula, codiceDiverso);
        assertNotEquals(aula, null);
        assertNotEquals(aula, "F01");
        assertTrue(aula.toString().contains("F01"));
    }
}