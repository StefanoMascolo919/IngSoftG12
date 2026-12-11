package it.unisa.diem.softeng.g12.roomly.model;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per RichiestaPrenotazione (RF10, RF11, STM01).
 */
class RichiestaPrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private FasciaOraria fascia09_11;
    private LocalDate dataInizio;

    @BeforeEach
    void setUp() throws ValidazioneException {
        aula = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash");
        fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        dataInizio = LocalDate.of(2026, 6, 10);
    }

    @Test
    void testStatoInizialeEFlagRicorrente() {
        RichiestaPrenotazione singola = new RichiestaPrenotazione(
                "R1", aula, docente, TipoAttivita.ESAME, "Appello", dataInizio, fascia09_11, null);
        RichiestaPrenotazione ricorrente = new RichiestaPrenotazione(
                "R2", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, fascia09_11, dataInizio.plusWeeks(2));

        assertEquals(StatoRichiesta.IN_ATTESA, singola.getStato());
        assertFalse(singola.isRicorrente());
        assertTrue(ricorrente.isRicorrente());
        assertEquals(dataInizio.plusWeeks(2), ricorrente.getDataTermineRicorrenza());
    }

    @Test
    void testTransizioniDiStatoValideEIllegali() {
        RichiestaPrenotazione r1 = new RichiestaPrenotazione(
                "R1", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, fascia09_11, null);
        r1.approva();
        assertEquals(StatoRichiesta.APPROVATA, r1.getStato());
        // Stato terminale: non può più essere né ri-approvata né rifiutata
        assertThrows(IllegalStateException.class, r1::approva);
        assertThrows(IllegalStateException.class, r1::rifiuta);

        RichiestaPrenotazione r2 = new RichiestaPrenotazione(
                "R2", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, fascia09_11, null);
        r2.rifiuta();
        assertEquals(StatoRichiesta.RIFIUTATA, r2.getStato());
        // Stato terminale: non può più essere né approvata né ri-rifiutata
        assertThrows(IllegalStateException.class, r2::approva);
        assertThrows(IllegalStateException.class, r2::rifiuta);
    }

    @Test
    void testIsScadutaRispettoAValoriLimite() {
        RichiestaPrenotazione r = new RichiestaPrenotazione(
                "R1", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, fascia09_11, null);

        // Inizio richiesta: 2026-06-10 09:00
        assertFalse(r.isScadutaRispettoA(LocalDateTime.of(2026, 6, 10, 8, 59))); // 1 minuto prima -> non scaduta
        assertFalse(r.isScadutaRispettoA(LocalDateTime.of(2026, 6, 10, 9, 0)));  // istante esatto -> non scaduta
        assertTrue(r.isScadutaRispettoA(LocalDateTime.of(2026, 6, 10, 9, 1)));   // 1 minuto dopo -> scaduta
        assertFalse(r.isScadutaRispettoA(null));                                 // input nullo -> false
    }

    @Test
    void testIsScadutaConCampiNulliEGetter() {
        LocalDateTime adesso = LocalDateTime.of(2026, 6, 10, 12, 0);

        RichiestaPrenotazione senzaData = new RichiestaPrenotazione(
                "R-ND", aula, docente, TipoAttivita.LEZIONE, "Corso", null, fascia09_11, null);
        RichiestaPrenotazione senzaFascia = new RichiestaPrenotazione(
                "R-NF", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, null, null);

        assertFalse(senzaData.isScadutaRispettoA(adesso));
        assertFalse(senzaFascia.isScadutaRispettoA(adesso));

        RichiestaPrenotazione completa = new RichiestaPrenotazione(
                "R1", aula, docente, TipoAttivita.SEMINARIO, "Seminario AI", dataInizio, fascia09_11, null);
        assertEquals("R1", completa.getId());
        assertSame(aula, completa.getAula());
        assertSame(docente, completa.getDocente());
        assertEquals(TipoAttivita.SEMINARIO, completa.getTipoAttivita());
        assertEquals("Seminario AI", completa.getDenominazione());
        assertEquals(dataInizio, completa.getDataInizio());
        assertEquals(fascia09_11, completa.getFasciaOraria());
    }

    @Test
    void testEqualsHashCodeEToString() {
        RichiestaPrenotazione r1 = new RichiestaPrenotazione(
                "R1", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, fascia09_11, null);
        RichiestaPrenotazione r1StessoId = new RichiestaPrenotazione(
                "R1", aula, docente, TipoAttivita.ESAME, "Altro", dataInizio.plusDays(1), fascia09_11, null);
        RichiestaPrenotazione r2 = new RichiestaPrenotazione(
                "R2", aula, docente, TipoAttivita.LEZIONE, "Corso", dataInizio, fascia09_11, null);

        assertEquals(r1, r1);
        assertEquals(r1, r1StessoId);
        assertEquals(r1.hashCode(), r1StessoId.hashCode());
        assertNotEquals(r1, r2);
        assertNotEquals(r1, null);
        assertNotEquals(r1, "R1");
        assertTrue(r1.toString().contains("IN_ATTESA"));
    }
}