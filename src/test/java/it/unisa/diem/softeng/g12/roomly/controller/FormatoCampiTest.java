package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per FormatoCampi (RNF01: validazione formato input della GUI).
 */
public class FormatoCampiTest {

    @Test
    void testDataValidaEErroriDiFormato() throws ValidazioneException {
        assertEquals(LocalDate.of(2026, 6, 15), FormatoCampi.data(" 15/06/2026 ", "Data"));

        ValidazioneException exNull = assertThrows(ValidazioneException.class,
                () -> FormatoCampi.data(null, "Data di inizio"));
        assertTrue(exNull.getMessage().contains("Data di inizio"));

        assertThrows(ValidazioneException.class, () -> FormatoCampi.data("   ", "Data"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-06-15", "15-06-2026", "32/01/2026", "10/13/2026", "abc", "31/02/2026", "29/02/2027"})    void testDataMalformataLanciaValidazioneException(String inputErrato) {
        ValidazioneException ex = assertThrows(ValidazioneException.class,
                () -> FormatoCampi.data(inputErrato, "Data"));
        assertTrue(ex.getMessage().contains("Data"));
    }

    @Test
    void testDataFacoltativa() throws ValidazioneException {
        assertNull(FormatoCampi.dataFacoltativa(null, "Data di ripristino"));
        assertNull(FormatoCampi.dataFacoltativa("   ", "Data di ripristino"));
        assertEquals(LocalDate.of(2026, 7, 1), FormatoCampi.dataFacoltativa("01/07/2026", "Data di ripristino"));

        assertThrows(ValidazioneException.class,
                () -> FormatoCampi.dataFacoltativa("non-una-data", "Data di ripristino"));
    }

    @Test
    void testOraEFasciaOraria() throws ValidazioneException {
        assertEquals(LocalTime.of(9, 30), FormatoCampi.ora(" 09:30 ", "Ora di inizio"));

        assertThrows(ValidazioneException.class, () -> FormatoCampi.ora(null, "Ora"));
        assertThrows(ValidazioneException.class, () -> FormatoCampi.ora("  ", "Ora"));
        assertThrows(ValidazioneException.class, () -> FormatoCampi.ora("9:00", "Ora"));   // manca lo zero iniziale (HH:mm)
        assertThrows(ValidazioneException.class, () -> FormatoCampi.ora("25:00", "Ora"));

        FasciaOraria fascia = FormatoCampi.fascia("09:00", "11:00");
        assertEquals(LocalTime.of(9, 0), fascia.getOraInizio());
        assertEquals(LocalTime.of(11, 0), fascia.getOraFine());

        // Orari invertiti o uguali vengono rifiutati da FasciaOraria
        assertThrows(ValidazioneException.class, () -> FormatoCampi.fascia("11:00", "09:00"));
        assertThrows(ValidazioneException.class, () -> FormatoCampi.fascia("09:00", "09:00"));
    }

    @Test
    void testInteroNonNegativo() throws ValidazioneException {
        // Campo vuoto o null -> per contratto restituisce 0
        assertEquals(0, FormatoCampi.intero(null, "Capienza"));
        assertEquals(0, FormatoCampi.intero("   ", "Capienza"));
        // Valore limite 0 e valore positivo con spazi
        assertEquals(0, FormatoCampi.intero("0", "Capienza"));
        assertEquals(120, FormatoCampi.intero(" 120 ", "Capienza"));

        // Valore limite negativo (-1) e testo non numerico -> ValidazioneException
        assertThrows(ValidazioneException.class, () -> FormatoCampi.intero("-1", "Capienza"));
        assertThrows(ValidazioneException.class, () -> FormatoCampi.intero("12.5", "Capienza"));
        assertThrows(ValidazioneException.class, () -> FormatoCampi.intero("cento", "Capienza"));
    }
}