package it.unisa.diem.softeng.g12.roomly;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.AuthController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RiepilogoImpatti;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.StatoRichiesta;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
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

/**
 * Test del sistema completo (end-to-end). Parte dai controller con i testi che l'utente scrive nella GUI,
 * attraversa SistemaRoomly, i gestori e la persistenza reale, e simula i riavvii dell'applicazione:
 * ogni Applicazione nuova ricarica il file salvato dalla precedente, come App all'avvio.
 * Solo la view JavaFX resta fuori: si prova a mano (sezione «Prova manuale» della checklist).
 */
public class RoomlyEndToEndTest {

    private static final DateTimeFormatter GG_MM_AAAA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @TempDir
    Path cartella;

    private Path file;

    /** Le stesse classi che App crea all'avvio, senza la finestra. */
    private static final class Applicazione {
        final AuthController auth;
        final AnagraficheController anagrafiche;
        final PrenotazioniController prenotazioni;
        final RichiesteController richieste;

        Applicazione(Path file) throws PersistenzaException {
            SistemaRoomly sistema = new SistemaRoomly(
                    new FileArchivioRepository(file), new EsportatoreCSV(), new Sha256PasswordHasher());
            sistema.avvia();
            auth = new AuthController(sistema);
            anagrafiche = new AnagraficheController(sistema);
            prenotazioni = new PrenotazioniController(sistema);
            richieste = new RichiesteController(sistema);
        }
    }

    @BeforeEach
    public void setUp() {
        file = cartella.resolve("archivio.dat");
    }

    private static String giorno(int traQuantiGiorni) {
        return LocalDate.now().plusDays(traQuantiGiorni).format(GG_MM_AAAA);
    }

    /** Primo avvio: crea l'Operatore, entra, inserisce due docenti e due aule come dai pannelli. */
    private Applicazione primoAvvioConDati() throws Exception {
        Applicazione app = new Applicazione(file);
        assertTrue(app.auth.onPrimoAvvio());
        app.auth.onCreaOperatore("admin@unisa.it", "Admin123!");
        assertEquals(Ruolo.OPERATORE, app.auth.onLogin("admin@unisa.it", "Admin123!"));
        app.anagrafiche.onInserisciDocente("D001", "Mario", "Rossi", "m.rossi@unisa.it", "Provv123!");
        app.anagrafiche.onInserisciDocente("D002", "Luigi", "Bianchi", "l.bianchi@unisa.it", "Provv456!");
        app.anagrafiche.onInserisciAula("F01", "Aula F1", "Edificio F", "Terra", "100", "Proiettore", StatoAula.DISPONIBILE, "");
        app.anagrafiche.onInserisciAula("F02", "Aula F2", "Edificio F", "Primo", "40", "", StatoAula.DISPONIBILE, "");
        return app;
    }

    @Test
    public void testScenarioCompletoTraTreRuoliConRiavvii() throws Exception {
        // Avvio 1 - Operatore: anagrafiche e una serie settimanale di 3 lezioni
        Applicazione app = primoAvvioConDati();
        app.prenotazioni.onInserisciRicorrente("F01", "D001", giorno(7), giorno(21), "09:00", "11:00",
                TipoAttivita.LEZIONE, "Analisi 1");
        app.auth.onLogout();

        // Avvio 2 - si riparte da Studente, che consulta ma non modifica
        app = new Applicazione(file);
        assertFalse(app.auth.onPrimoAvvio());
        assertEquals(Ruolo.STUDENTE, app.auth.getRuoloCorrente());
        assertEquals(3, app.prenotazioni.onCerca("", "", "", "", null).size());
        assertEquals(2, app.anagrafiche.onCercaDocenti("").size());
        Applicazione studente = app;
        assertThrows(AutorizzazioneException.class, () ->
                studente.anagrafiche.onInserisciDocente("D003", "Giulia", "Verdi", "g.verdi@unisa.it", "Provv789!"));

        // Docente: cambia la password provvisoria e invia una richiesta
        assertEquals(Ruolo.DOCENTE, app.auth.onLogin("m.rossi@unisa.it", "Provv123!"));
        app.auth.onCambiaPassword("Provv123!", "Mia123!");
        app.richieste.onInviaRichiesta("F02", giorno(10), "", "14:00", "16:00", TipoAttivita.ESAME, "Appello");
        assertEquals(StatoRichiesta.IN_ATTESA, app.richieste.onElencaMieRichieste().get(0).getStato());
        Applicazione docente = app;
        assertThrows(AutorizzazioneException.class, docente.richieste::onElencaInAttesa);
        app.auth.onLogout();

        // Avvio 3 - vale solo la password nuova; l'Operatore approva e esporta
        app = new Applicazione(file);
        Applicazione terzo = app;
        assertThrows(AutorizzazioneException.class, () -> terzo.auth.onLogin("m.rossi@unisa.it", "Provv123!"));
        app.auth.onLogin("admin@unisa.it", "Admin123!");
        List<RichiestaPrenotazione> inAttesa = app.richieste.onElencaInAttesa();
        assertEquals(1, inAttesa.size());
        app.richieste.onApprova(inAttesa.get(0).getId());
        assertEquals(4, app.prenotazioni.onCerca("", "", "", "", null).size());

        RiepilogoImpatti impatti = app.anagrafiche.onImpattiAula("F01");
        assertEquals(3, impatti.getPrenotazioniCoinvolte());
        assertEquals(0, impatti.getRichiesteCoinvolte());

        Path csv = cartella.resolve("prenotazioni.csv");
        app.prenotazioni.onEsportaCSV(csv);
        List<String> righe = Files.readAllLines(csv);
        assertEquals(5, righe.size(), "Intestazione e 4 prenotazioni");
        assertTrue(righe.get(2).contains("Appello"), "Ordine di data: tra 7 e 14 giorni c'è l'esame approvato");
        app.auth.onLogout();

        // Avvio 4 - il docente vede la richiesta approvata e la prenotazione creata
        app = new Applicazione(file);
        assertEquals(Ruolo.DOCENTE, app.auth.onLogin("m.rossi@unisa.it", "Mia123!"));
        assertEquals(StatoRichiesta.APPROVATA, app.richieste.onElencaMieRichieste().get(0).getStato());
        List<Prenotazione> esami = app.prenotazioni.onCerca("F02", "D001", "", "", TipoAttivita.ESAME);
        assertEquals(1, esami.size());
        assertEquals("Appello", esami.get(0).getDenominazione());
    }

    @Test
    public void testCascateEIndisponibilitaRestanoDopoIlRiavvio() throws Exception {
        Applicazione app = primoAvvioConDati();
        app.prenotazioni.onInserisciSingola("F01", "D001", giorno(2), "09:00", "11:00", TipoAttivita.LEZIONE, "Dentro il periodo");
        app.prenotazioni.onInserisciSingola("F01", "D001", giorno(5), "09:00", "11:00", TipoAttivita.LEZIONE, "Giorno di ripristino");
        app.prenotazioni.onInserisciSingola("F02", "D002", giorno(3), "11:00", "13:00", TipoAttivita.SEMINARIO, "Seminario Bianchi");

        // Come AulePanel: prima gli impatti per la conferma, poi l'operazione
        assertEquals(1, app.anagrafiche.onImpattiIndisponibilita("F01", giorno(5)).getPrenotazioniCoinvolte());
        app.anagrafiche.onImpostaIndisponibilita("F01", giorno(5));

        // Come DocentiPanel: impatti e cancellazione del docente D002
        assertEquals(1, app.anagrafiche.onImpattiDocente("D002").getPrenotazioniCoinvolte());
        app.anagrafiche.onCancellaDocente("D002");
        app.auth.onLogout();

        Applicazione riavviata = new Applicazione(file);
        Aula f01 = riavviata.anagrafiche.onCercaAule("F01", "").get(0);
        assertEquals(StatoAula.NON_DISPONIBILE, f01.getStato());
        assertEquals(LocalDate.now().plusDays(5), f01.getDataRipristino());
        assertEquals(1, riavviata.anagrafiche.onCercaDocenti("").size());
        List<Prenotazione> rimaste = riavviata.prenotazioni.onCerca("", "", "", "", null);
        assertEquals(1, rimaste.size());
        assertEquals("Giorno di ripristino", rimaste.get(0).getDenominazione());

        // L'aula non disponibile non compare tra le aule libere del periodo
        List<Aula> libere = riavviata.prenotazioni.onCercaAuleLibere(giorno(3), "09:00", "11:00", "");
        assertEquals(1, libere.size());
        assertEquals("F02", libere.get(0).getCodiceIdentificativo());
    }

    @Test
    public void testErroriDiInputComeDallaGuiNonModificanoIlFile() throws Exception {
        Applicazione app = primoAvvioConDati();
        app.prenotazioni.onInserisciSingola("F01", "D001", giorno(14), "09:00", "11:00", TipoAttivita.LEZIONE, "Analisi 1");
        byte[] prima = Files.readAllBytes(file);

        // RNF01: ogni errore di formato nomina il campo sbagliato
        ValidazioneException capienza = assertThrows(ValidazioneException.class, () ->
                app.anagrafiche.onInserisciAula("F03", "Aula F3", "Edificio F", "Terra", "cento", "", StatoAula.DISPONIBILE, ""));
        assertTrue(capienza.getMessage().contains("Capienza"));
        ValidazioneException data = assertThrows(ValidazioneException.class, () ->
                app.prenotazioni.onInserisciSingola("F02", "D001", "2026-12-15", "09:00", "11:00", TipoAttivita.LEZIONE, "X"));
        assertTrue(data.getMessage().contains("gg/mm/aaaa"));
        assertThrows(ValidazioneException.class, () ->
                app.prenotazioni.onInserisciSingola("F02", "D001", giorno(14), "11:00", "09:00", TipoAttivita.LEZIONE, "X"));
        assertThrows(ValidazioneException.class, () ->
                app.anagrafiche.onInserisciDocente("D003", "Giulia", "Verdi", "verdi-senza-chiocciola", "Provv789!"));

        // RF06.c: una serie che si sovrappone anche in una sola data non viene registrata
        ConflittoPrenotazioneException conflitto = assertThrows(ConflittoPrenotazioneException.class, () ->
                app.prenotazioni.onInserisciRicorrente("F01", "D002", giorno(7), giorno(21), "10:00", "12:00",
                        TipoAttivita.LEZIONE, "Fisica"));
        assertEquals(1, conflitto.getConflitti().size());

        // Nessuna operazione fallita ha salvato: il file è identico byte per byte
        assertArrayEquals(prima, Files.readAllBytes(file), "Il file dell'archivio è cambiato");
        assertEquals(1, new Applicazione(file).prenotazioni.onCerca("", "", "", "", null).size());
    }
}