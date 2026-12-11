package it.unisa.diem.softeng.g12.roomly.service;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Operatore;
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
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatoreCSV;
import it.unisa.diem.softeng.g12.roomly.persistence.FileArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test di integrazione inter-modulo tra SistemaRoomly e la persistenza reale
 * (SD01-SD04, Sez. 8 Coesione/Accoppiamento, RF08, RF14, RF15, RNF02, RNF03).
 * Usa FileArchivioRepository, EsportatoreCSV e Sha256PasswordHasher reali su una cartella temporanea.
 */
public class SistemaRoomlyIntegrationTest {

    @TempDir
    Path cartella;

    private Path file;
    private FasciaOraria fascia;
    private FasciaOraria fascia11_13;

    @BeforeEach
    public void setUp() throws Exception {
        file = cartella.resolve("archivio.dat");
        fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        fascia11_13 = new FasciaOraria(LocalTime.of(11, 0), LocalTime.of(13, 0));
    }

    /** Crea e avvia un nuovo sistema sul file dell'archivio: equivale ad aprire l'applicazione. */
    private SistemaRoomly avvia() throws PersistenzaException {
        SistemaRoomly sistema = new SistemaRoomly(
                new FileArchivioRepository(file), new EsportatoreCSV(), new Sha256PasswordHasher());
        sistema.avvia();
        return sistema;
    }

    /** Primo avvio con Operatore, due docenti e due aule, poi login come Operatore. */
    private SistemaRoomly avviaConDati() throws Exception {
        SistemaRoomly sistema = avvia();
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin123!");
        sistema.login("admin@unisa.it", "Admin123!");
        sistema.inserisciDocente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "Rossi123!");
        sistema.inserisciDocente("D002", "l.bianchi@unisa.it", "Luigi", "Bianchi", "Bianchi123!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);
        sistema.inserisciAula("F02", "Aula F2", "Edificio F", "Primo", 40, "", StatoAula.DISPONIBILE, null);
        return sistema;
    }

    /**
     * SD04 / RF08 / RF09.a-d / RNF02 (Inversione delle dipendenze verso PasswordHasher e ArchivioRepository):
     * verifica il primo avvio senza scrittura superflua, il salvataggio della password solo come hash
     * (mai in chiaro nel file) e la ripartenza della sessione dal ruolo STUDENTE dopo il riavvio.
     */
    @Test
    public void testPrimoAvvioEPasswordSalvateSoloComeHash() throws Exception {
        SistemaRoomly primo = avvia();
        assertFalse(Files.exists(file), "Al primo avvio senza modifiche il file non deve essere creato");
        assertFalse(primo.esisteOperatore());

        primo.creaOperatoreIniziale("admin@unisa.it", "Admin123!");
        assertTrue(Files.exists(file));

        // RNF02: la password non compare in chiaro nel file
        String contenuto = new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
        assertFalse(contenuto.contains("Admin123!"));

        SistemaRoomly riavviato = avvia();
        assertTrue(riavviato.esisteOperatore());
        assertEquals(Ruolo.STUDENTE, riavviato.getRuoloCorrente(), "La sessione non si salva: si riparte da Studente");
        assertThrows(AutorizzazioneException.class, () -> riavviato.login("admin@unisa.it", "Sbagliata1!"));
        assertEquals(Ruolo.OPERATORE, riavviato.login("admin@unisa.it", "Admin123!"));
    }

    /**
     * RF09.e / RF08.b / RNF02 (Persistenza credenziali aggiornate):
     * verifica che il cambio password di un Docente aggiorni l'hash su disco e resti valido dopo il riavvio.
     */
    @Test
    public void testCambioPasswordDocenteSopravviveAlRiavvio() throws Exception {
        SistemaRoomly sistema = avviaConDati();
        sistema.logout();
        sistema.login("m.rossi@unisa.it", "Rossi123!");
        sistema.cambiaPassword("Rossi123!", "Nuova456!");

        SistemaRoomly riavviato = avvia();
        assertThrows(AutorizzazioneException.class, () -> riavviato.login("m.rossi@unisa.it", "Rossi123!"));
        assertEquals(Ruolo.DOCENTE, riavviato.login("m.rossi@unisa.it", "Nuova456!"));
    }

    /**
     * SD01 (Accoppiamento per dati con VerificatoreSovrapposizioni, nessun accoppiamento di controllo, RNF03):
     * un conflitto su una data intermedia non scrive nulla su disco; le modifiche su singola occorrenza
     * e su serie futura sopravvivono correttamente al riavvio.
     */
    @Test
    public void testSD01_AtomicitaRicorrenzaEModificheSuDisco() throws Exception {
        SistemaRoomly sistema = avviaConDati();
        LocalDate inizio = LocalDate.now().plusDays(7);
        LocalDate secondaSettimana = inizio.plusWeeks(1);
        LocalDate termine = inizio.plusWeeks(2); // 3 occorrenze

        // Prenotazione bloccante sulla seconda settimana in F01
        sistema.inserisciPrenotazioneSingola("F01", "D002", TipoAttivita.SEMINARIO, "Blocco", secondaSettimana, fascia);

        ConflittoPrenotazioneException ex = assertThrows(ConflittoPrenotazioneException.class, () ->
                sistema.inserisciPrenotazioneRicorrente("F01", "D001", TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia));
        assertEquals(1, ex.getConflitti().size());
        assertEquals(secondaSettimana, ex.getConflitti().get(0).getData());
        assertEquals(1, new FileArchivioRepository(file).carica().getPrenotazioni().size());

        // Serie valida su F02, poi modifica singola (1a) e serie futura (2a e 3a)
        List<Prenotazione> serie = sistema.inserisciPrenotazioneRicorrente(
                "F02", "D001", TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia);
        sistema.modificaOccorrenza(serie.get(0).getId(), "F02", "D001", TipoAttivita.LEZIONE, "Lezione 1 Mod", inizio, fascia11_13);
        sistema.modificaSerieFutura(serie.get(1).getId(), "F02", "D001", TipoAttivita.ESAME, "Esame Serie", fascia11_13);

        SistemaRoomly riavviato = avvia();
        List<Prenotazione> suDisco = riavviato.cercaPrenotazioni(new FiltroPrenotazioni("F02", null, null, null, null));
        assertEquals(3, suDisco.size());
        assertEquals("Lezione 1 Mod", suDisco.get(0).getDenominazione());
        assertEquals(TipoAttivita.ESAME, suDisco.get(1).getTipoAttivita());
        assertEquals(TipoAttivita.ESAME, suDisco.get(2).getTipoAttivita());
    }

    /**
     * SD02 (Unico accoppiamento orizzontale GestoreRichieste -> GestorePrenotazioni, UC17 flusso 3a):
     * richiesta ricorrente salvata IN_ATTESA senza occupare l'aula; conflitto sopravvenuto blocca
     * l'approvazione lasciandola IN_ATTESA su disco; rimosso il conflitto, l'approvazione persiste la serie.
     */
    @Test
    public void testSD02_IntegrazioneRichiesteEPrenotazioniSuDisco() throws Exception {
        SistemaRoomly sistema = avviaConDati();
        sistema.logout();

        LocalDate inizio = LocalDate.now().plusDays(10);
        LocalDate termine = inizio.plusWeeks(1); // 2 settimane

        // Docente invia richiesta ricorrente
        sistema.login("m.rossi@unisa.it", "Rossi123!");
        RichiestaPrenotazione richiesta = sistema.inviaRichiesta("F01", TipoAttivita.LEZIONE, "IngSoft", inizio, termine, fascia);
        sistema.logout();

        ArchivioDati dopoInvio = new FileArchivioRepository(file).carica();
        assertEquals(1, dopoInvio.getRichieste().size());
        assertEquals(StatoRichiesta.IN_ATTESA, dopoInvio.getRichieste().get(0).getStato());
        assertTrue(dopoInvio.getPrenotazioni().isEmpty());

        // Conflitto sopravvenuto inserito dall'Operatore sulla seconda data
        sistema.login("admin@unisa.it", "Admin123!");
        Prenotazione conflitto = sistema.inserisciPrenotazioneSingola("F01", "D002", TipoAttivita.ESAME, "Appello", termine, fascia);

        assertThrows(ConflittoPrenotazioneException.class, () -> sistema.approvaRichiesta(richiesta.getId()));
        ArchivioDati dopoConflitto = new FileArchivioRepository(file).carica();
        assertEquals(StatoRichiesta.IN_ATTESA, dopoConflitto.getRichieste().get(0).getStato());
        assertEquals(1, dopoConflitto.getPrenotazioni().size());

        // Rimosso il conflitto, approva e verifica dopo il riavvio
        sistema.cancellaOccorrenza(conflitto.getId());
        List<Prenotazione> create = sistema.approvaRichiesta(richiesta.getId());
        assertEquals(2, create.size());

        SistemaRoomly riavviato = avvia();
        riavviato.login("admin@unisa.it", "Admin123!");
        assertTrue(riavviato.elencaRichiesteInAttesa().isEmpty());
        List<Prenotazione> confermate = riavviato.cercaPrenotazioni(null);
        assertEquals(2, confermate.size());
        assertEquals(confermate.get(0).getIdSerie(), confermate.get(1).getIdSerie());
    }

    /**
     * Stamp coupling su ArchivioDati + Aggregazione (Sez. 3.3, 3.6, 8.2):
     * cancellare Docente e Aula dalle mappe condivise preserva integro e leggibile lo storico su disco.
     */
    @Test
    public void testCancellazioneDocenteEAulaSuDiscoPreservaLoStorico() throws Exception {
        // Archivio preparato a mano: contiene una prenotazione passata, che dalla facciata non si può inserire
        Sha256PasswordHasher hasher = new Sha256PasswordHasher();
        ArchivioDati iniziale = new ArchivioDati();
        iniziale.setOperatore(new Operatore("admin@unisa.it", hasher.hash("Admin123!")));
        Docente rossi = new Docente("D001", "m.rossi@unisa.it", "Mario", "Rossi", hasher.hash("Rossi123!"));
        Aula f01 = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        iniziale.getDocenti().put("D001", rossi);
        iniziale.getAule().put("F01", f01);
        iniziale.getPrenotazioni().add(new Prenotazione("P-STORICO", null, f01, rossi, TipoAttivita.LEZIONE,
                "Lezione passata", LocalDate.now().minusDays(10), fascia));
        new FileArchivioRepository(file).salva(iniziale);

        SistemaRoomly sistema = avvia();
        sistema.login("admin@unisa.it", "Admin123!");
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Futura",
                LocalDate.now().plusDays(3), fascia);
        sistema.logout();
        sistema.login("m.rossi@unisa.it", "Rossi123!");
        sistema.inviaRichiesta("F01", TipoAttivita.ESAME, "Appello", LocalDate.now().plusDays(6), null, fascia);
        sistema.logout();

        sistema.login("admin@unisa.it", "Admin123!");
        RiepilogoImpatti impattiDoc = sistema.calcolaImpattiDocente("D001");
        assertEquals(1, impattiDoc.getPrenotazioniCoinvolte());
        assertEquals(1, impattiDoc.getRichiesteCoinvolte());

        sistema.cancellaDocente("D001");
        sistema.cancellaAula("F01");

        SistemaRoomly riavviato = avvia();
        riavviato.login("admin@unisa.it", "Admin123!");
        assertTrue(riavviato.elencaDocenti().isEmpty());
        assertTrue(riavviato.elencaAule().isEmpty());
        assertTrue(riavviato.elencaRichiesteInAttesa().isEmpty(), "La richiesta del docente/aula cancellati è rifiutata");

        List<Prenotazione> rimaste = riavviato.cercaPrenotazioni(null);
        assertEquals(1, rimaste.size(), "Resta solo lo storico");
        assertEquals("P-STORICO", rimaste.get(0).getId());
        assertEquals("Rossi", rimaste.get(0).getDocente().getCognome());
        assertEquals("F01", rimaste.get(0).getAula().getCodiceIdentificativo());
    }

    /**
     * SD03 (Coesione sequenziale del Facade su 3 gestori disaccoppiati, RF14):
     * calcolaImpatti senza scrittura su disco, poi impostaIndisponibilita con cascata su prenotazioni
     * e richieste, preservando il giorno di ripristino.
     */
    @Test
    public void testSD03_IndisponibilitaSuDiscoCascataEGiornoDiRipristinoCompreso() throws Exception {
        SistemaRoomly sistema = avviaConDati();
        LocalDate oggi = LocalDate.now();
        LocalDate ripristino = oggi.plusDays(5);
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Dentro", oggi.plusDays(2), fascia);
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Giorno di ripristino", ripristino, fascia);
        sistema.logout();

        sistema.login("m.rossi@unisa.it", "Rossi123!");
        sistema.inviaRichiesta("F01", TipoAttivita.SEMINARIO, "Seminario", oggi.plusDays(3), null, fascia);
        sistema.logout();

        // Passo 1 (SD03): calcolaImpatti non altera il file su disco
        sistema.login("admin@unisa.it", "Admin123!");
        RiepilogoImpatti impatti = sistema.calcolaImpattiIndisponibilita("F01", ripristino);
        assertEquals(1, impatti.getPrenotazioniCoinvolte());
        assertEquals(1, impatti.getRichiesteCoinvolte());
        assertEquals(2, new FileArchivioRepository(file).carica().getPrenotazioni().size());

        // Passo 2 (SD03): applica indisponibilità e verifica dopo riavvio
        sistema.impostaIndisponibilitaAula("F01", ripristino);

        SistemaRoomly riavviato = avvia();
        Aula f01 = riavviato.cercaAule("F01", null).get(0);
        assertEquals(StatoAula.NON_DISPONIBILE, f01.getStato());
        assertEquals(ripristino, f01.getDataRipristino());

        List<Prenotazione> rimaste = riavviato.cercaPrenotazioni(null);
        assertEquals(1, rimaste.size());
        assertEquals("Giorno di ripristino", rimaste.get(0).getDenominazione());

        assertFalse(riavviato.cercaAuleLibere(oggi.plusDays(2), fascia11_13, null).stream()
                .anyMatch(a -> a.getCodiceIdentificativo().equals("F01")));
        assertTrue(riavviato.cercaAuleLibere(ripristino, fascia11_13, null).stream()
                .anyMatch(a -> a.getCodiceIdentificativo().equals("F01")));

        riavviato.login("m.rossi@unisa.it", "Rossi123!");
        assertEquals(StatoRichiesta.RIFIUTATA, riavviato.elencaRichiesteDocente().get(0).getStato());
    }

    /**
     * SD04 (Inversione delle dipendenze verso FileArchivioRepository, RF08, RF11.d, RF14.b):
     * all'avvio del sistema le aule che hanno raggiunto la data di ripristino tornano DISPONIBILI,
     * le richieste IN_ATTESA scadute diventano RIFIUTATE e l'archivio aggiornato viene salvato su disco.
     */
    @Test
    public void testAvvioRipristinaAuleERifiutaRichiesteScaduteESalva() throws Exception {
        ArchivioDati iniziale = new ArchivioDati();
        Aula f01 = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        f01.impostaNonDisponibile(LocalDate.now());
        Docente rossi = new Docente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "hash");
        iniziale.getAule().put("F01", f01);
        iniziale.getDocenti().put("D001", rossi);
        iniziale.getRichieste().add(new RichiestaPrenotazione("R-SCADUTA", f01, rossi, TipoAttivita.SEMINARIO,
                "Seminario", LocalDate.now().minusDays(1), fascia, null));
        new FileArchivioRepository(file).salva(iniziale);

        avvia();

        // Rilegge il file con il solo repository: l'avvio deve aver salvato gli aggiornamenti
        ArchivioDati suDisco = new FileArchivioRepository(file).carica();
        assertEquals(StatoAula.DISPONIBILE, suDisco.getAule().get("F01").getStato());
        assertEquals(StatoRichiesta.RIFIUTATA, suDisco.getRichieste().get(0).getStato());
    }

    /**
     * RNF03 (Affidabilità in scrittura tramite file temporaneo .tmp, coesione funzionale di FileArchivioRepository):
     * un errore di I/O durante il salvataggio propaga PersistenzaException e lascia intatto
     * l'archivio precedente già presente su disco.
     */
    @Test
    public void testErroreDiScritturaNonToccaIlFileGiaSalvato() throws Exception {
        SistemaRoomly sistema = avviaConDati();

        // Una cartella non vuota con il nome del file temporaneo impedisce il salvataggio
        Path blocco = cartella.resolve("archivio.dat.tmp");
        Files.createDirectories(blocco);
        Files.writeString(blocco.resolve("x"), "x");

        assertThrows(PersistenzaException.class, () ->
                sistema.inserisciDocente("D003", "g.verdi@unisa.it", "Giulia", "Verdi", "Verdi123!"));

        Files.delete(blocco.resolve("x"));
        Files.delete(blocco);

        // Sul disco c'è ancora l'archivio di prima, integro (RNF03)
        SistemaRoomly riavviato = avvia();
        assertEquals(2, riavviato.elencaDocenti().size());
        assertTrue(riavviato.cercaDocenti("D003").isEmpty());
    }

    /**
     * RF08.a / RNF03 (Gestione errori di lettura dell'archivio):
     * un file di archivio corrotto provoca PersistenzaException all'avvio senza essere
     * sovrascritto da un archivio vuoto.
     */
    @Test
    public void testFileCorrottoSegnalatoSenzaSovrascriverlo() throws Exception {
        Files.writeString(file, "questo non e' un archivio");

        assertThrows(PersistenzaException.class, this::avvia);
        assertEquals("questo non e' un archivio", Files.readString(file), "Il file non deve essere sovrascritto");
    }

    /**
     * RF15 / RF07.a (Inversione delle dipendenze verso EsportatorePrenotazioni, coesione funzionale di EsportatoreCSV):
     * dopo il riavvio l'esportazione crea il file CSV reale (anche in sottocartelle nuove),
     * ordinato cronologicamente e con escape RFC 4180 sui campi contenenti ';'.
     */
    @Test
    public void testEsportazioneCSVRealeDopoIlRiavvio() throws Exception {
        SistemaRoomly sistema = avviaConDati();
        LocalDate inizio = LocalDate.now().plusDays(7);
        sistema.inserisciPrenotazioneRicorrente("F01", "D001", TipoAttivita.LEZIONE, "Analisi 1",
                inizio, inizio.plusWeeks(1), fascia);
        sistema.inserisciPrenotazioneSingola("F02", "D002", TipoAttivita.LEZIONE, "Laboratorio; gruppo A",
                inizio.plusDays(1), fascia);

        SistemaRoomly riavviato = avvia();
        riavviato.login("admin@unisa.it", "Admin123!");
        Path csv = cartella.resolve("export").resolve("prenotazioni.csv");
        riavviato.esportaPrenotazioniCSV(csv);

        List<String> righe = Files.readAllLines(csv, StandardCharsets.UTF_8);
        assertEquals(4, righe.size(), "Intestazione e 3 prenotazioni");
        assertTrue(righe.get(0).startsWith("Data;"));
        assertTrue(righe.get(1).startsWith(inizio.toString()), "Ordine cronologico");
        assertTrue(righe.get(1).contains("F01 - Aula F1;Rossi Mario;LEZIONE;Analisi 1"));
        assertTrue(righe.get(2).endsWith("\"Laboratorio; gruppo A\""), "Il campo con ';' va tra virgolette");
    }

    /**
     * Serializzazione del grafo di ArchivioDati e stamp coupling (Sez. 3.3, 8.2):
     * verifica che, dopo la modifica di un'aula e di un docente e il successivo riavvio,
     * le prenotazioni deserializzate condividano ancora gli stessi riferimenti in memoria
     * (assertSame) con le anagrafiche di ArchivioDati e non copie disallineate.
     */
    @Test
    public void testCoerenzaRiferimentiDopoDeserializzazione() throws Exception {
        SistemaRoomly sistema = avviaConDati();
        LocalDate data = LocalDate.now().plusDays(4);

        // 1. Registra una prenotazione su F01 e D001
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Ingegneria", data, fascia);

        // 2. Modifica i dati anagrafici di aula e docente DOPO la creazione della prenotazione
        sistema.modificaAula("F01", "Aula F1 Rinnovata", "Edificio F", "Terra", 150, "LIM");
        sistema.modificaDocente("D001", "mario.rossi2@unisa.it", "Mario Luigi", "Rossi-Verdi");

        // 3. Simula chiusura e riavvio ricaricando l'archivio da disco
        SistemaRoomly riavviato = avvia();
        Aula aulaCaricata = riavviato.cercaAule("F01", null).get(0);
        Docente docenteCaricato = riavviato.cercaDocenti("D001").get(0);
        Prenotazione prenCaricata = riavviato.cercaPrenotazioni(null).get(0);

        // 4. Verifica identità dei riferimenti (==) e valori aggiornati
        assertSame(aulaCaricata, prenCaricata.getAula(),
                "La prenotazione deserializzata deve puntare alla stessa istanza Aula dell'archivio");
        assertSame(docenteCaricato, prenCaricata.getDocente(),
                "La prenotazione deserializzata deve puntare alla stessa istanza Docente dell'archivio");
        assertEquals("Aula F1 Rinnovata", prenCaricata.getAula().getNome());
        assertEquals(150, prenCaricata.getAula().getCapienza());
        assertEquals("Rossi-Verdi", prenCaricata.getDocente().getCognome());

        // 5. Un'ulteriore modifica DOPO il riavvio si riflette subito anche sulla prenotazione esistente
        riavviato.login("admin@unisa.it", "Admin123!");
        riavviato.modificaAula("F01", "Aula Magna F1", "Edificio F", "Terra", 180, "LIM e Microfono");
        assertEquals("Aula Magna F1", riavviato.cercaPrenotazioni(null).get(0).getAula().getNome());
    }
}