package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatoreCSV;
import it.unisa.diem.softeng.g12.roomly.persistence.FileArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per PrenotazioniController (RF04.c, RF05, RF07, RF12, RF13, RF15).
 */
public class PrenotazioniControllerTest {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @TempDir
    Path tempDir;

    private PrenotazioniController controller;

    @BeforeEach
    void setUp() throws Exception {
        SistemaRoomly sistema = new SistemaRoomly(
                new FileArchivioRepository(tempDir.resolve("archivio.dat")),
                new EsportatoreCSV(),
                new Sha256PasswordHasher());
        sistema.avvia();
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin123!");
        sistema.login("admin@unisa.it", "Admin123!");
        sistema.inserisciDocente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "Doc123!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);
        sistema.inserisciAula("F02", "Aula F2", "Edificio F", "Primo", 50, "", StatoAula.DISPONIBILE, null);
        controller = new PrenotazioniController(sistema);
    }

    @Test
    void testInserisciSingolaRicercaEControlloIntervalloDate() throws Exception {
        LocalDate giorno = LocalDate.now().plusDays(5);
        String strGiorno = giorno.format(FMT_DATA);

        controller.onInserisciSingola("F01", "D001", strGiorno, "09:00", "11:00", TipoAttivita.LEZIONE, "Analisi");

        List<Prenotazione> trovate = controller.onCerca("F01", "D001", strGiorno, strGiorno, TipoAttivita.LEZIONE);
        assertEquals(1, trovate.size());
        assertEquals("Analisi", trovate.get(0).getDenominazione());

        // Controllo proprio del controller: data finale precedente a quella iniziale
        String prima = giorno.minusDays(1).format(FMT_DATA);
        assertThrows(ValidazioneException.class,
                () -> controller.onCerca(null, null, strGiorno, prima, null));

        // Formato data errato
        assertThrows(ValidazioneException.class,
                () -> controller.onCerca(null, null, "2026-06-10", null, null));
    }

    @Test
    void testRicorrenzaModificheECancellazioni() throws Exception {
        LocalDate inizio = LocalDate.now().plusDays(7);
        LocalDate termine = inizio.plusWeeks(2); // 3 occorrenze
        String strInizio = inizio.format(FMT_DATA);
        String strTermine = termine.format(FMT_DATA);

        controller.onInserisciRicorrente("F01", "D001", strInizio, strTermine, "09:00", "11:00", TipoAttivita.LEZIONE, "Corso");
        List<Prenotazione> serie = controller.onCerca(null, null, null, null, null);
        assertEquals(3, serie.size());

        // Modifica della sola prima occorrenza
        controller.onModificaOccorrenza(serie.get(0).getId(), "F02", "D001", strInizio, "11:00", "13:00", TipoAttivita.SEMINARIO, "Seminario");
        List<Prenotazione> dopoModSingola = controller.onCerca("F02", null, null, null, TipoAttivita.SEMINARIO);
        assertEquals(1, dopoModSingola.size());

        // Modifica della serie futura dalla seconda occorrenza in poi
        controller.onModificaSerieFutura(serie.get(1).getId(), "F02", "D001", "14:00", "16:00", TipoAttivita.ESAME, "Esame");
        assertEquals(2, controller.onCerca("F02", null, null, null, TipoAttivita.ESAME).size());

        // Cancellazione singola e poi cancellazione della serie residua
        controller.onCancellaOccorrenza(serie.get(0).getId());
        assertEquals(2, controller.onCerca(null, null, null, null, null).size());

        controller.onCancellaSerieFutura(serie.get(1).getId());
        assertTrue(controller.onCerca(null, null, null, null, null).isEmpty());
    }

    @Test
    void testCercaAuleLibereEEsportaCSV() throws Exception {
        String strGiorno = LocalDate.now().plusDays(5).format(FMT_DATA);
        controller.onInserisciSingola("F01", "D001", strGiorno, "09:00", "11:00", TipoAttivita.LEZIONE, "Algoritmi");

        // F01 è occupata, resta solo F02 (capienza 50)
        List<Aula> libere = controller.onCercaAuleLibere(strGiorno, "09:00", "11:00", "");
        assertEquals(1, libere.size());
        assertEquals("F02", libere.get(0).getCodiceIdentificativo());
        assertTrue(controller.onCercaAuleLibere(strGiorno, "09:00", "11:00", "80").isEmpty());

        // Errori di formato
        assertThrows(ValidazioneException.class,
                () -> controller.onCercaAuleLibere(strGiorno, "11:00", "09:00", ""));

        // Esportazione CSV reale su disco
        Path csv = tempDir.resolve("export_controller.csv");
        controller.onEsportaCSV(csv);
        assertTrue(Files.exists(csv));
        assertTrue(Files.readString(csv).contains("Algoritmi"));
    }
}