package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.RiepilogoImpatti;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatoreCSV;
import it.unisa.diem.softeng.g12.roomly.persistence.FileArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per AnagraficheController (RF01-RF04, RF14).
 */
public class AnagraficheControllerTest {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @TempDir
    Path tempDir;

    private AnagraficheController controller;

    @BeforeEach
    void setUp() throws Exception {
        SistemaRoomly sistema = new SistemaRoomly(
                new FileArchivioRepository(tempDir.resolve("archivio.dat")),
                new EsportatoreCSV(),
                new Sha256PasswordHasher());
        sistema.avvia();
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin123!");
        sistema.login("admin@unisa.it", "Admin123!");
        controller = new AnagraficheController(sistema);
    }

    @Test
    void testCrudERicercaDocenti() throws Exception {
        // Verifica il corretto mapping dei parametri (codice, nome, cognome, email, password)
        controller.onInserisciDocente("D001", "Mario", "Rossi", "m.rossi@unisa.it", "Temp123!");
        controller.onInserisciDocente("D002", "Anna", "Bianchi", "a.bianchi@unisa.it", "Temp123!");

        // Ramo testo vuoto/null -> elenco completo ordinato
        List<Docente> tutti = controller.onCercaDocenti("   ");
        assertEquals(2, tutti.size());
        assertEquals("Bianchi", tutti.get(0).getCognome());
        assertEquals("Rossi", tutti.get(1).getCognome());
        assertEquals("m.rossi@unisa.it", tutti.get(1).getEmail());

        // Ramo ricerca parziale
        List<Docente> filtrati = controller.onCercaDocenti("ros");
        assertEquals(1, filtrati.size());

        // Modifica
        controller.onModificaDocente("D001", "Mario Luigi", "Rossi", "mario.rossi@unisa.it");
        Docente modificato = controller.onCercaDocenti("D001").get(0);
        assertEquals("Mario Luigi", modificato.getNome());
        assertEquals("mario.rossi@unisa.it", modificato.getEmail());

        // Impatti e cancellazione
        RiepilogoImpatti impatti = controller.onImpattiDocente("D001");
        assertFalse(impatti.hasImpatti());
        controller.onCancellaDocente("D001");
        assertEquals(1, controller.onCercaDocenti(null).size());
    }

    @Test
    void testValidazioneCapienzaEDataSuAule() throws Exception {
        // Capienza obbligatoria su inserimento
        assertThrows(ValidazioneException.class, () ->
                controller.onInserisciAula("F01", "Aula F1", "Edificio F", "Terra", "", "", StatoAula.DISPONIBILE, ""));
        assertThrows(ValidazioneException.class, () ->
                controller.onInserisciAula("F01", "Aula F1", "Edificio F", "Terra", "abc", "", StatoAula.DISPONIBILE, ""));
        // Data di ripristino malformata
        assertThrows(ValidazioneException.class, () ->
                controller.onInserisciAula("F01", "Aula F1", "Edificio F", "Terra", "80", "", StatoAula.NON_DISPONIBILE, "2026-07-01"));

        controller.onInserisciAula("F01", "Aula F1", "Edificio F", "Terra", "80", "", StatoAula.DISPONIBILE, "");

        // Capienza obbligatoria su modifica
        assertThrows(ValidazioneException.class, () ->
                controller.onModificaAula("F01", "Aula F1", "Edificio F", "Terra", "   ", ""));
        // Capienza minima non valida in ricerca
        assertThrows(ValidazioneException.class, () -> controller.onCercaAule("", "non-numero"));
        // Data ripristino malformata in indisponibilità
        assertThrows(ValidazioneException.class, () -> controller.onImpattiIndisponibilita("F01", "errata"));
    }

    @Test
    void testCrudRicercaEIndisponibilitaAula() throws Exception {
        controller.onInserisciAula("F01", "Aula F1", "Edificio F", "Terra", "80", "Proiettore", StatoAula.DISPONIBILE, "");
        controller.onInserisciAula("P01", "Aula Magna", "Edificio P", "Terra", "200", "", StatoAula.DISPONIBILE, null);

        // Tutti i rami di onCercaAule: vuoto, per testo, per capienza minima
        assertEquals(2, controller.onCercaAule("", "").size());
        assertEquals(1, controller.onCercaAule("magna", "").size());
        assertEquals(1, controller.onCercaAule(null, "150").size());

        // Modifica
        controller.onModificaAula("F01", "Lab F1", "Edificio F", "Primo", "100", "LIM");
        assertEquals(100, controller.onCercaAule("F01", "").get(0).getCapienza());

        // Indisponibilità con data formattata gg/mm/aaaa e ripristino
        String dataRipristino = LocalDate.now().plusDays(10).format(FMT_DATA);
        assertFalse(controller.onImpattiIndisponibilita("F01", dataRipristino).hasImpatti());
        controller.onImpostaIndisponibilita("F01", dataRipristino);
        assertEquals(StatoAula.NON_DISPONIBILE, controller.onCercaAule("F01", "").get(0).getStato());

        controller.onRipristinaDisponibilita("F01");
        assertEquals(StatoAula.DISPONIBILE, controller.onCercaAule("F01", "").get(0).getStato());

        // Impatti e cancellazione aula
        assertFalse(controller.onImpattiAula("F01").hasImpatti());
        controller.onCancellaAula("F01");
        assertEquals(1, controller.onCercaAule(null, null).size());
    }
}