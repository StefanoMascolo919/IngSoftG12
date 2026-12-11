package it.unisa.diem.softeng.g12.roomly.model;

import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per ConflittoPrenotazione e ConflittoPrenotazioneException (RF06).
 */
class ConflittoPrenotazioneTest {

    @Test
    void testConflittoConESenzaPrenotazione() throws ValidazioneException {
        LocalDate data = LocalDate.of(2026, 6, 15);
        Aula aula = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        Docente docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash");
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p = new Prenotazione("P1", null, aula, docente, TipoAttivita.LEZIONE, "Analisi", data, fascia);

        // Caso 1: conflitto con prenotazione esistente
        ConflittoPrenotazione conPrenotazione = new ConflittoPrenotazione(data, "Aula occupata", p);
        assertEquals(data, conPrenotazione.getData());
        assertEquals("Aula occupata", conPrenotazione.getMotivo());
        assertSame(p, conPrenotazione.getPrenotazione());
        assertTrue(conPrenotazione.toString().contains("Analisi"));

        // Caso 2: conflitto per aula non disponibile (prenotazione == null)
        ConflittoPrenotazione senzaPrenotazione = new ConflittoPrenotazione(data, "Aula non disponibile", null);
        assertNull(senzaPrenotazione.getPrenotazione());
        assertEquals("2026-06-15 - Aula non disponibile", senzaPrenotazione.toString());
    }

    @Test
    void testEccezioneConflittoListaImmutabileENullSafe() {
        LocalDate data = LocalDate.of(2026, 6, 15);
        ConflittoPrenotazione c = new ConflittoPrenotazione(data, "Conflitto", null);

        // Lista null -> restituisce lista vuota senza lanciare NullPointerException
        ConflittoPrenotazioneException exVuota = new ConflittoPrenotazioneException("Errore", null);
        assertTrue(exVuota.getConflitti().isEmpty());

        // Copia difensiva e immutabilità: modificare la lista originale o quella restituita non deve alterare l'eccezione
        List<ConflittoPrenotazione> listaOriginale = new ArrayList<>();
        listaOriginale.add(c);
        ConflittoPrenotazioneException ex = new ConflittoPrenotazioneException("Errore", listaOriginale);
        listaOriginale.clear();

        assertEquals(1, ex.getConflitti().size());
        assertThrows(UnsupportedOperationException.class, () -> ex.getConflitti().add(c));
    }
}