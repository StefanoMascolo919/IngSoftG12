package it.unisa.diem.softeng.g12.roomly.model;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per FiltroPrenotazioni (RF07, RF13).
 */
class FiltroPrenotazioniTest {

    private Aula aulaF01;
    private Docente docenteD001;
    private FasciaOraria fascia;
    private Prenotazione prenotazione;

    @BeforeEach
    void setUp() throws ValidazioneException {
        aulaF01 = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        docenteD001 = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash");
        fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        prenotazione = new Prenotazione(
                "P1", null, aulaF01, docenteD001, TipoAttivita.LEZIONE,
                "Ingegneria", LocalDate.of(2026, 6, 15), fascia);
    }

    @Test
    void testFiltroVuotoENullInput() {
        FiltroPrenotazioni vuoto = new FiltroPrenotazioni(null, null, null, null, null);
        assertTrue(vuoto.soddisfa(prenotazione));
        assertFalse(vuoto.soddisfa((Prenotazione) null));
        assertFalse(vuoto.soddisfa((RichiestaPrenotazione) null));
    }

    @Test
    void testSoddisfaPrenotazioneSingoliCriteriECombinazioneAnd() {
        LocalDate giorno = LocalDate.of(2026, 6, 15);

        // Corrispondenza case-insensitive e estremi [dataDa, dataA] inclusi
        FiltroPrenotazioni tuttiCorrispondenti = new FiltroPrenotazioni(
                "f01", "d001", giorno, giorno, TipoAttivita.LEZIONE);
        assertTrue(tuttiCorrispondenti.soddisfa(prenotazione));

        // Ogni singolo criterio non corrispondente deve far restituire false
        assertFalse(new FiltroPrenotazioni("F02", null, null, null, null).soddisfa(prenotazione));
        assertFalse(new FiltroPrenotazioni(null, "D002", null, null, null).soddisfa(prenotazione));
        assertFalse(new FiltroPrenotazioni(null, null, giorno.plusDays(1), null, null).soddisfa(prenotazione));
        assertFalse(new FiltroPrenotazioni(null, null, null, giorno.minusDays(1), null).soddisfa(prenotazione));
        assertFalse(new FiltroPrenotazioni(null, null, null, null, TipoAttivita.ESAME).soddisfa(prenotazione));
    }

    @Test
    void testSoddisfaRichiestaSingolaERicorrenteSovrappostaAlPeriodo() {
        // Richiesta ricorrente dal 10 al 24 giugno
        RichiestaPrenotazione ricorrente = new RichiestaPrenotazione(
                "R1", aulaF01, docenteD001, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 6, 10), fascia, LocalDate.of(2026, 6, 24));

        // Periodo filtro [15 giugno, 20 giugno] interseca [10, 24] -> true
        FiltroPrenotazioni interseca = new FiltroPrenotazioni(
                "f01", "d001", LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 20), TipoAttivita.LEZIONE);
        assertTrue(interseca.soddisfa(ricorrente));

        // Filtro completamente prima [1, 9 giugno] o completamente dopo [25, 30 giugno] -> false
        assertFalse(new FiltroPrenotazioni(null, null, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 9), null)
                .soddisfa(ricorrente));
        assertFalse(new FiltroPrenotazioni(null, null, LocalDate.of(2026, 6, 25), LocalDate.of(2026, 6, 30), null)
                .soddisfa(ricorrente));

        // Richiesta singola fuori per aula, docente o tipo
        RichiestaPrenotazione singola = new RichiestaPrenotazione(
                "R2", aulaF01, docenteD001, TipoAttivita.ESAME, "Appello",
                LocalDate.of(2026, 6, 15), fascia, null);
        assertTrue(new FiltroPrenotazioni("F01", "D001", LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 15), TipoAttivita.ESAME)
                .soddisfa(singola));
        assertFalse(new FiltroPrenotazioni("F99", null, null, null, null).soddisfa(singola));
        assertFalse(new FiltroPrenotazioni(null, "D999", null, null, null).soddisfa(singola));
        assertFalse(new FiltroPrenotazioni(null, null, null, null, TipoAttivita.SEMINARIO).soddisfa(singola));
    }

    @Test
    void testCriteriSoloSpaziGetterEConfiniRichiestaRicorrente() {
        // Stringhe di soli spazi devono comportarsi come filtro non attivo (ramo !isBlank() == false)
        FiltroPrenotazioni soloSpazi = new FiltroPrenotazioni("   ", "   ", null, null, null);
        assertTrue(soloSpazi.soddisfa(prenotazione));

        RichiestaPrenotazione ricorrente = new RichiestaPrenotazione(
                "R1", aulaF01, docenteD001, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 6, 10), fascia, LocalDate.of(2026, 6, 24));
        assertTrue(soloSpazi.soddisfa(ricorrente));

        // Confini esatti inclusi: filtro che tocca solo il primo giorno (10) o solo l'ultimo giorno (24)
        assertTrue(new FiltroPrenotazioni(null, null, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), null)
                .soddisfa(ricorrente));
        assertTrue(new FiltroPrenotazioni(null, null, LocalDate.of(2026, 6, 24), LocalDate.of(2026, 6, 30), null)
                .soddisfa(ricorrente));

        // Verifica dei getter del Parameter Object
        LocalDate da = LocalDate.of(2026, 6, 1);
        LocalDate a = LocalDate.of(2026, 6, 30);
        FiltroPrenotazioni completo = new FiltroPrenotazioni("F01", "D001", da, a, TipoAttivita.LEZIONE);
        assertEquals("F01", completo.getCodiceAula());
        assertEquals("D001", completo.getCodiceDocente());
        assertEquals(da, completo.getDataDa());
        assertEquals(a, completo.getDataA());
        assertEquals(TipoAttivita.LEZIONE, completo.getTipoAttivita());
    }
}