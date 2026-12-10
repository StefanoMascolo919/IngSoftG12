package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.StatoRichiesta;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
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
 * Test per RichiesteController (RF10, RF11).
 */
public class RichiesteControllerTest {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @TempDir
    Path tempDir;

    private SistemaRoomly sistema;
    private RichiesteController controller;

    @BeforeEach
    void setUp() throws Exception {
        sistema = new SistemaRoomly(
                new FileArchivioRepository(tempDir.resolve("archivio.dat")),
                new EsportatoreCSV(),
                new Sha256PasswordHasher());
        sistema.avvia();
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin123!");
        sistema.login("admin@unisa.it", "Admin123!");
        sistema.inserisciDocente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "Doc123!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);
        sistema.logout();

        controller = new RichiesteController(sistema);
    }

    @Test
    void testWorkflowCompletoRichiesteSingolaERicorrente() throws Exception {
        LocalDate inizio = LocalDate.now().plusDays(7);
        String strInizio = inizio.format(FMT_DATA);
        String strFine = inizio.plusWeeks(1).format(FMT_DATA);
        String strAltroGiorno = inizio.plusDays(2).format(FMT_DATA);

        // Docente invia 1 richiesta ricorrente e 1 singola (dataTermine vuota)
        sistema.login("m.rossi@unisa.it", "Doc123!");
        controller.onInviaRichiesta("F01", strInizio, strFine, "09:00", "11:00", TipoAttivita.LEZIONE, "Corso Ricorrente");
        controller.onInviaRichiesta("F01", strAltroGiorno, "", "14:00", "16:00", TipoAttivita.ESAME, "Appello Singolo");

        List<RichiestaPrenotazione> mie = controller.onElencaMieRichieste();
        assertEquals(2, mie.size());
        sistema.logout();

        // Operatore elenca in attesa, approva la prima e rifiuta la seconda
        sistema.login("admin@unisa.it", "Admin123!");
        List<RichiestaPrenotazione> inAttesa = controller.onElencaInAttesa();
        assertEquals(2, inAttesa.size());

        controller.onApprova(inAttesa.get(0).getId());
        controller.onRifiuta(inAttesa.get(1).getId());

        assertTrue(controller.onElencaInAttesa().isEmpty());
        assertEquals(2, sistema.cercaPrenotazioni(null).size());
        sistema.logout();

        // Il Docente vede gli stati aggiornati
        sistema.login("m.rossi@unisa.it", "Doc123!");
        List<RichiestaPrenotazione> aggiornate = controller.onElencaMieRichieste();
        assertEquals(StatoRichiesta.APPROVATA, aggiornate.get(0).getStato());
        assertEquals(StatoRichiesta.RIFIUTATA, aggiornate.get(1).getStato());
    }

    @Test
    void testValidazioneFormatoEPermessi() throws Exception {
        sistema.login("m.rossi@unisa.it", "Doc123!");

        // Formati errati bloccati dal controller tramite FormatoCampi
        assertThrows(ValidazioneException.class, () ->
                controller.onInviaRichiesta("F01", "data-errata", "", "09:00", "11:00", TipoAttivita.LEZIONE, "Corso"));
        assertThrows(ValidazioneException.class, () ->
                controller.onInviaRichiesta("F01", LocalDate.now().plusDays(5).format(FMT_DATA), "", "11:00", "09:00", TipoAttivita.LEZIONE, "Corso"));

        // Permessi: il Docente non può vedere la coda dell'Operatore
        assertThrows(AutorizzazioneException.class, controller::onElencaInAttesa);
    }
}