package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per EsportatoreCSV (RF15).
 */
class EsportatoreCSVTest {

    @TempDir
    Path tempDir;

    @Test
    void testEsportaPrenotazioniScriveCampiConSeparatorePuntoEVirgola() 
            throws PersistenzaException, IOException, ValidazioneException{
        EsportatorePrenotazioni esportatore = new EsportatoreCSV();
        Path destinazione = tempDir.resolve("prenotazioni.csv");

        Aula aula = new Aula("P3", "Aula P3", "Edificio E", "1", 120, "");
        Docente docente = new Docente("D010", "lbianchi@unisa.it", "Luca", "Bianchi", "hash");
        Prenotazione p1 = new Prenotazione(
                "ID-1",
                null,
                aula,
                docente,
                TipoAttivita.LEZIONE,
                "Basi di Dati",
                LocalDate.of(2026, 12, 10),
                new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0)));
        Prenotazione p2 = new Prenotazione(
                "ID-2",
                "SERIE-1",
                aula,
                docente,
                TipoAttivita.ESAME,
                "Esame Basi di Dati",
                LocalDate.of(2026, 12, 17),
                new FasciaOraria(LocalTime.of(14, 30), LocalTime.of(17, 30)));

        esportatore.esporta(List.of(p1, p2), destinazione);

        assertTrue(Files.exists(destinazione));
        List<String> righe = Files.readAllLines(destinazione);
        assertTrue(righe.size() >= 2);

        String contenutoCompleto = String.join("\n", righe);
        assertTrue(contenutoCompleto.contains(";"));
        assertTrue(contenutoCompleto.contains("P3"));
        assertTrue(contenutoCompleto.contains("Bianchi"));
        assertTrue(contenutoCompleto.contains("Basi di Dati"));
        assertTrue(contenutoCompleto.contains("Esame Basi di Dati"));
        assertTrue(contenutoCompleto.contains("09:00"));
        assertTrue(contenutoCompleto.contains("11:00"));
        assertTrue(contenutoCompleto.contains("14:30"));
        assertTrue(contenutoCompleto.contains("17:30"));
    }

    @Test
    void testEsportaElencoVuotoCreaFileSenzaErrori() throws PersistenzaException {
        EsportatorePrenotazioni esportatore = new EsportatoreCSV();
        Path destinazione = tempDir.resolve("vuoto.csv");

        esportatore.esporta(Collections.emptyList(), destinazione);

        assertTrue(Files.exists(destinazione));
    }

    @Test
    void testEsportaSuPercorsoNonValidoLanciaPersistenzaException() throws IOException {
        EsportatorePrenotazioni esportatore = new EsportatoreCSV();
        Path fileEsistente = tempDir.resolve("blocco");
        Files.writeString(fileEsistente, "x");
        Path percorsoImpossibile = fileEsistente.resolve("prenotazioni.csv");

        assertThrows(PersistenzaException.class,
                () -> esportatore.esporta(Collections.emptyList(), percorsoImpossibile));
    }

    @Test
    void testIntestazioneEsattaEEscapeCaratteriSpeciali()
            throws PersistenzaException, IOException, ValidazioneException {
        EsportatorePrenotazioni esportatore = new EsportatoreCSV();
        Path destinazione = tempDir.resolve("escape.csv");

        Aula aula = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        Docente docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash");
        Prenotazione conCaratteriSpeciali = new Prenotazione(
                "ID-ESC", null, aula, docente, TipoAttivita.SEMINARIO,
                "Seminario; \"AI\" & Test",
                LocalDate.of(2026, 12, 20),
                new FasciaOraria(LocalTime.of(10, 0), LocalTime.of(12, 0)));

        esportatore.esporta(List.of(conCaratteriSpeciali), destinazione);

        List<String> righe = Files.readAllLines(destinazione);
        assertEquals(2, righe.size()); // 1 intestazione + 1 prenotazione
        assertEquals("Data;Ora Inizio;Ora Fine;Aula;Docente;Tipo Attività;Denominazione", righe.get(0));
        // Il campo con ';' e '"' deve essere racchiuso tra virgolette e con le virgolette interne raddoppiate
        assertTrue(righe.get(1).endsWith(";\"Seminario; \"\"AI\"\" & Test\""));
    }

    @Test
    void testEsportaIgnoraElementiNulliNellaLista()
            throws PersistenzaException, IOException, ValidazioneException {
        EsportatorePrenotazioni esportatore = new EsportatoreCSV();
        Path destinazione = tempDir.resolve("con_null.csv");

        Aula aula = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        Docente docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash");
        Prenotazione valida = new Prenotazione(
                "ID-1", null, aula, docente, TipoAttivita.LEZIONE, "Analisi",
                LocalDate.of(2026, 12, 21),
                new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Arrays.asList consente di inserire null (List.of lancerebbe NullPointerException prima di chiamare esporta)
        esportatore.esporta(Arrays.asList(valida, null), destinazione);

        List<String> righe = Files.readAllLines(destinazione);
        assertEquals(2, righe.size());
    }

    @Test
    void testEsportaConParametriNulliLanciaPersistenzaException() {
        EsportatorePrenotazioni esportatore = new EsportatoreCSV();
        Path destinazione = tempDir.resolve("test.csv");

        assertThrows(PersistenzaException.class, () -> esportatore.esporta(null, destinazione));
        assertThrows(PersistenzaException.class, () -> esportatore.esporta(Collections.emptyList(), null));
    }
}