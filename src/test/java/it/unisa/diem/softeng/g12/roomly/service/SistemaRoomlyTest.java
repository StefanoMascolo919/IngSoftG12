package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RiepilogoImpatti;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.StatoRichiesta;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.persistence.ArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatorePrenotazioni;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione del Facade SistemaRoomly e dei servizi di dominio (RF01-RF15, RNF02-RNF03).
 */
public class SistemaRoomlyTest {

    /**
     * Repository fittizio in memoria per tracciare i salvataggi, simulare errori I/O
     * e isolare i test dal file system.
     */
    private static class InMemoryArchivioRepository implements ArchivioRepository {
        private ArchivioDati archivioSalvato;
        private int conteggioSalvataggi = 0;
        private boolean fallisciSalvataggio = false;

        @Override
        public ArchivioDati carica() {
            return archivioSalvato;
        }

        @Override
        public void salva(ArchivioDati archivio) throws PersistenzaException {
            if (fallisciSalvataggio) {
                throw new PersistenzaException("Errore I/O simulato in scrittura.");
            }
            this.archivioSalvato = archivio;
            this.conteggioSalvataggi++;
        }
    }

    /**
     * Esportatore fittizio in memoria per verificare l'invocazione dell'export CSV.
     */
    private static class FakeEsportatore implements EsportatorePrenotazioni {
        private List<Prenotazione> ultimeEsportate;
        private Path ultimaDestinazione;

        @Override
        public void esporta(List<Prenotazione> prenotazioni, Path destinazione) throws PersistenzaException {
            this.ultimeEsportate = new ArrayList<>(prenotazioni);
            this.ultimaDestinazione = destinazione;
        }
    }

    private InMemoryArchivioRepository repository;
    private FakeEsportatore esportatore;
    private SistemaRoomly sistema;

    @BeforeEach
    public void setUp() throws Exception {
        repository = new InMemoryArchivioRepository();
        esportatore = new FakeEsportatore();
        sistema = new SistemaRoomly(repository, esportatore, new Sha256PasswordHasher());
        sistema.avvia();
    }

    @Test
    public void testErroriCostruttoreAvvioEPropagazionePersistenza() {
        assertThrows(NullPointerException.class, () ->
                new SistemaRoomly(null, esportatore, new Sha256PasswordHasher()));
        assertThrows(NullPointerException.class, () ->
                new SistemaRoomly(repository, null, new Sha256PasswordHasher()));
        assertThrows(NullPointerException.class, () ->
                new SistemaRoomly(repository, esportatore, null));

        // Chiamare metodi prima di avvia() deve lanciare IllegalStateException
        SistemaRoomly nonAvviato = new SistemaRoomly(repository, esportatore, new Sha256PasswordHasher());
        assertThrows(IllegalStateException.class, nonAvviato::esisteOperatore);
        assertThrows(IllegalStateException.class, nonAvviato::elencaAule);

        // Errore in scrittura propagato come PersistenzaException
        repository.fallisciSalvataggio = true;
        assertThrows(PersistenzaException.class, () ->
                sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!"));
    }

    @Test
    public void testPrimoAvvioEConfigurazioneOperatore() throws Exception {
        assertEquals(0, repository.conteggioSalvataggi);
        assertEquals(Ruolo.STUDENTE, sistema.getRuoloCorrente());
        assertFalse(sistema.esisteOperatore());

        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        assertTrue(sistema.esisteOperatore());
        assertEquals(1, repository.conteggioSalvataggi);

        Ruolo ruolo = sistema.login("admin@unisa.it", "Admin1234!");
        assertEquals(Ruolo.OPERATORE, ruolo);
        assertEquals(Ruolo.OPERATORE, sistema.getRuoloCorrente());

        sistema.cambiaPassword("Admin1234!", "NuovaPass123!");
        assertEquals(2, repository.conteggioSalvataggi);

        sistema.logout();
        assertEquals(Ruolo.STUDENTE, sistema.getRuoloCorrente());
        assertEquals(Ruolo.OPERATORE, sistema.login("admin@unisa.it", "NuovaPass123!"));
    }

    @Test
    public void testControlloPermessiBloccoOperazioniNonAutorizzate() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);

        // Ruolo OPERATORE: non può inviare richieste o elencare richieste come Docente
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertThrows(AutorizzazioneException.class, () ->
                sistema.inviaRichiesta("F01", TipoAttivita.LEZIONE, "Analisi I",
                        LocalDate.now().plusDays(5), null, fascia));
        assertThrows(AutorizzazioneException.class, () -> sistema.elencaRichiesteDocente());
        sistema.logout();

        // Ruolo STUDENTE: sola lettura, nessuna operazione di modifica o richiesta
        assertThrows(AutorizzazioneException.class, () ->
                sistema.inserisciAula("F02", "Aula F2", "Edificio F", "Terra", 50, "", StatoAula.DISPONIBILE, null));
        assertThrows(AutorizzazioneException.class, () ->
                sistema.inserisciDocente("D002", "luigi.verdi@unisa.it", "Luigi", "Verdi", "Doc1234!"));
        assertThrows(AutorizzazioneException.class, () ->
                sistema.inviaRichiesta("F01", TipoAttivita.LEZIONE, "Analisi I",
                        LocalDate.now().plusDays(5), null, fascia));
        assertThrows(AutorizzazioneException.class, () ->
                sistema.esportaPrenotazioniCSV(Path.of("export.csv")));

        // Ruolo DOCENTE: può inviare richieste ma non gestire anagrafiche, prenotazioni, approvazioni o CSV
        assertEquals(Ruolo.DOCENTE, sistema.login("mario.rossi@unisa.it", "Doc1234!"));
        assertThrows(AutorizzazioneException.class, () ->
                sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Analisi I",
                        LocalDate.now().plusDays(5), fascia));
        assertThrows(AutorizzazioneException.class, () -> sistema.cancellaDocente("D001"));
        assertThrows(AutorizzazioneException.class, () -> sistema.cancellaAula("F01"));
        assertThrows(AutorizzazioneException.class, () -> sistema.elencaRichiesteInAttesa());
        assertThrows(AutorizzazioneException.class, () ->
                sistema.esportaPrenotazioniCSV(Path.of("export.csv")));
    }

    @Test
    public void testGestioneAnagraficheModificaERicerca() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");

        sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        Docente docMod = sistema.modificaDocente("D001", "m.rossi@unisa.it", "Mario Luigi", "Rossi");
        assertEquals("m.rossi@unisa.it", docMod.getEmail());
        assertEquals(1, sistema.cercaDocenti("ros").size());

        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 80, "Proiettore", StatoAula.DISPONIBILE, null);
        Aula aulaMod = sistema.modificaAula("F01", "Aula F1 Rinnovata", "Edificio F", "Primo", 120, "LIM");
        assertEquals(120, aulaMod.getCapienza());
        assertEquals("Aula F1 Rinnovata", aulaMod.getNome());
        assertEquals(1, sistema.cercaAule("rinnovata", 100).size());
        assertTrue(sistema.cercaAule("rinnovata", 150).isEmpty());
    }

    @Test
    public void testCicloCompletoPrenotazioniRicorrentiEAuleLibere() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);
        sistema.inserisciAula("F02", "Aula F2", "Edificio F", "Primo", 60, "", StatoAula.DISPONIBILE, null);

        LocalDate inizio = LocalDate.now().plusDays(7);
        LocalDate termine = inizio.plusWeeks(2); // 3 occorrenze settimanali
        FasciaOraria fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria fascia11_13 = new FasciaOraria(LocalTime.of(11, 0), LocalTime.of(13, 0));

        List<Prenotazione> serie = sistema.inserisciPrenotazioneRicorrente(
                "F01", "D001", TipoAttivita.LEZIONE, "Ingegneria", inizio, termine, fascia09_11);
        assertEquals(3, serie.size());

        // Cerca aule libere nella prima data e fascia: F01 è occupata, resta solo F02
        List<Aula> libere = sistema.cercaAuleLibere(inizio, fascia09_11, 50);
        assertEquals(1, libere.size());
        assertEquals("F02", libere.get(0).getCodiceIdentificativo());

        // Modifica della sola prima occorrenza (spostata alle 11:00-13:00)
        Prenotazione modSingola = sistema.modificaOccorrenza(
                serie.get(0).getId(), "F01", "D001", TipoAttivita.LEZIONE, "Ingegneria Mod", inizio, fascia11_13);
        assertEquals(fascia11_13, modSingola.getFasciaOraria());

        // Modifica dalla seconda occorrenza in poi (spostate in aula F02)
        List<Prenotazione> modSerie = sistema.modificaSerieFutura(
                serie.get(1).getId(), "F02", "D001", TipoAttivita.SEMINARIO, "Seminario Serie", fascia09_11);
        assertEquals(2, modSerie.size());
        assertEquals("F02", modSerie.get(0).getAula().getCodiceIdentificativo());
        assertEquals("F02", modSerie.get(1).getAula().getCodiceIdentificativo());

        // Cancellazione della sola prima occorrenza
        sistema.cancellaOccorrenza(serie.get(0).getId());
        assertEquals(2, sistema.cercaPrenotazioni(null).size());

        // Cancellazione della serie futura a partire dalla seconda occorrenza
        sistema.cancellaSerieFutura(serie.get(1).getId());
        assertTrue(sistema.cercaPrenotazioni(null).isEmpty());
    }

    @Test
    public void testWorkflowRichiestaDocenteApprovazioneERifiuto() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);
        sistema.logout();

        // Docente invia una richiesta ricorrente (2 settimane) e una singola
        sistema.login("mario.rossi@unisa.it", "Doc1234!");
        LocalDate inizio = LocalDate.now().plusDays(7);
        LocalDate fine = inizio.plusWeeks(1);
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));

        RichiestaPrenotazione daApprovare = sistema.inviaRichiesta(
                "F01", TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine, fascia);
        RichiestaPrenotazione daRifiutare = sistema.inviaRichiesta(
                "F01", TipoAttivita.ESAME, "Appello Extra", inizio.plusDays(2), null, fascia);
        assertEquals(StatoRichiesta.IN_ATTESA, daApprovare.getStato());
        assertEquals(2, sistema.elencaRichiesteDocente().size());
        sistema.logout();

        // Operatore approva la prima e rifiuta manualmente la seconda
        sistema.login("admin@unisa.it", "Admin1234!");
        assertEquals(2, sistema.elencaRichiesteInAttesa().size());

        List<Prenotazione> create = sistema.approvaRichiesta(daApprovare.getId());
        assertEquals(2, create.size());
        assertEquals(StatoRichiesta.APPROVATA, daApprovare.getStato());

        sistema.rifiutaRichiesta(daRifiutare.getId());
        assertEquals(StatoRichiesta.RIFIUTATA, daRifiutare.getStato());

        assertEquals(0, sistema.elencaRichiesteInAttesa().size());
        assertEquals(2, sistema.cercaPrenotazioni(null).size());
    }

    @Test
    public void testIndisponibilitaAulaECascataSuPrenotazioniERichieste() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);

        LocalDate oggi = LocalDate.now();
        LocalDate dataRipristino = oggi.plusDays(5);
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(10, 0), LocalTime.of(12, 0));

        // 1 prenotazione DENTRO il periodo di indisponibilità (oggi + 2)
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Lezione 1", oggi.plusDays(2), fascia);
        // 1 prenotazione ESATTAMENTE il giorno del ripristino (oggi + 5): deve sopravvivere
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Lezione Ripristino", dataRipristino, fascia);
        // 1 prenotazione DOPO il ripristino (oggi + 10): deve sopravvivere
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Lezione 2", oggi.plusDays(10), fascia);
        sistema.logout();

        // 1 richiesta in attesa dentro il periodo di indisponibilità (oggi + 3)
        sistema.login("mario.rossi@unisa.it", "Doc1234!");
        RichiestaPrenotazione reqCoinvolta = sistema.inviaRichiesta(
                "F01", TipoAttivita.ESAME, "Appello", oggi.plusDays(3), null, fascia);
        sistema.logout();

        // Operatore calcola impatti fino a dataRipristino esclusa
        sistema.login("admin@unisa.it", "Admin1234!");
        RiepilogoImpatti impatti = sistema.calcolaImpattiIndisponibilita("F01", dataRipristino);
        assertEquals(1, impatti.getPrenotazioniCoinvolte());
        assertEquals(1, impatti.getRichiesteCoinvolte());

        // Applica indisponibilità e verifica la cascata
        sistema.impostaIndisponibilitaAula("F01", dataRipristino);

        List<Prenotazione> rimaste = sistema.cercaPrenotazioni(null);
        assertEquals(2, rimaste.size());
        assertEquals("Lezione Ripristino", rimaste.get(0).getDenominazione());
        assertEquals("Lezione 2", rimaste.get(1).getDenominazione());
        assertEquals(StatoRichiesta.RIFIUTATA, reqCoinvolta.getStato());
        assertEquals(StatoAula.NON_DISPONIBILE, sistema.elencaAule().get(0).getStato());

        // Indisponibilità a tempo indeterminato (dataRipristino == null) cancella tutte le future rimaste
        sistema.impostaIndisponibilitaAula("F01", null);
        assertTrue(sistema.cercaPrenotazioni(null).isEmpty());

        // Ripristino manuale
        sistema.ripristinaDisponibilitaAula("F01");
        assertEquals(StatoAula.DISPONIBILE, sistema.elencaAule().get(0).getStato());
    }

    @Test
    public void testCancellazioneDocentePreservaStoricoERimuoveFuture() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        Docente d1 = sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        Aula a1 = sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);

        LocalDate oggi = LocalDate.now();
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(16, 0));

        // Prenotazione passata inserita direttamente nello storico dell'archivio
        Prenotazione passata = new Prenotazione(
                "P-STORICO", null, a1, d1, TipoAttivita.LEZIONE, "Storico", oggi.minusDays(5), fascia);
        repository.archivioSalvato.getPrenotazioni().add(passata);

        // Prenotazione futura tramite Facade
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Futura", oggi.plusDays(4), fascia);

        RiepilogoImpatti impatti = sistema.calcolaImpattiDocente("D001");
        assertEquals(1, impatti.getPrenotazioniCoinvolte());
        assertEquals(0, impatti.getRichiesteCoinvolte());

        sistema.cancellaDocente("D001");

        assertTrue(sistema.elencaDocenti().isEmpty());
        List<Prenotazione> prenotazioniInArchivio = sistema.cercaPrenotazioni(
                new FiltroPrenotazioni(null, "D001", null, null, null));
        assertEquals(1, prenotazioniInArchivio.size());
        assertEquals("P-STORICO", prenotazioniInArchivio.get(0).getId());
    }

    @Test
    public void testCancellazioneAulaPreservaStoricoERimuoveFutureERichieste() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        Docente d1 = sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        Aula a1 = sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);

        LocalDate oggi = LocalDate.now();
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(16, 0));

        // 1 prenotazione passata nello storico + 1 futura
        Prenotazione passata = new Prenotazione(
                "P-AULA-STORICO", null, a1, d1, TipoAttivita.LEZIONE, "Storico Aula", oggi.minusDays(3), fascia);
        repository.archivioSalvato.getPrenotazioni().add(passata);
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Futura Aula", oggi.plusDays(4), fascia);
        sistema.logout();

        // 1 richiesta in attesa su F01
        sistema.login("mario.rossi@unisa.it", "Doc1234!");
        RichiestaPrenotazione req = sistema.inviaRichiesta(
                "F01", TipoAttivita.ESAME, "Esame F01", oggi.plusDays(6), null, fascia);
        sistema.logout();

        // Calcolo impatti e cancellazione aula
        sistema.login("admin@unisa.it", "Admin1234!");
        RiepilogoImpatti impatti = sistema.calcolaImpattiAula("F01");
        assertEquals(1, impatti.getPrenotazioniCoinvolte());
        assertEquals(1, impatti.getRichiesteCoinvolte());

        sistema.cancellaAula("F01");

        assertTrue(sistema.elencaAule().isEmpty());
        assertEquals(StatoRichiesta.RIFIUTATA, req.getStato());
        List<Prenotazione> rimaste = sistema.cercaPrenotazioni(new FiltroPrenotazioni("F01", null, null, null, null));
        assertEquals(1, rimaste.size());
        assertEquals("P-AULA-STORICO", rimaste.get(0).getId());
    }

    @Test
    public void testAvvioAggiornaAuleERichiesteScaduteConSalvataggio() throws Exception {
        ArchivioDati archivioPreesistente = new ArchivioDati();
        Aula aulaScaduta = new Aula("F01", "Aula F1", "Edificio F", "Terra", 80, "");
        aulaScaduta.impostaNonDisponibile(LocalDate.now()); // Data di ripristino raggiunta oggi
        archivioPreesistente.getAule().put("F01", aulaScaduta);

        Docente doc = new Docente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "hash");
        archivioPreesistente.getDocenti().put("D001", doc);

        RichiestaPrenotazione richiestaScaduta = new RichiestaPrenotazione(
                "R-OLD", aulaScaduta, doc, TipoAttivita.SEMINARIO, "Seminario",
                LocalDate.now().minusDays(1),
                new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0)),
                null);
        archivioPreesistente.getRichieste().add(richiestaScaduta);

        repository.archivioSalvato = archivioPreesistente;
        repository.conteggioSalvataggi = 0;

        SistemaRoomly nuovoSistema = new SistemaRoomly(repository, esportatore, new Sha256PasswordHasher());
        nuovoSistema.avvia();

        assertEquals(1, repository.conteggioSalvataggi);
        assertEquals(StatoAula.DISPONIBILE, aulaScaduta.getStato());
        assertEquals(StatoRichiesta.RIFIUTATA, richiestaScaduta.getStato());
    }

    @Test
    public void testEsportazioneCSV() throws Exception {
        sistema.creaOperatoreIniziale("admin@unisa.it", "Admin1234!");
        sistema.login("admin@unisa.it", "Admin1234!");
        sistema.inserisciDocente("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Doc1234!");
        sistema.inserisciAula("F01", "Aula F1", "Edificio F", "Terra", 100, "", StatoAula.DISPONIBILE, null);
        sistema.inserisciPrenotazioneSingola("F01", "D001", TipoAttivita.LEZIONE, "Algoritmi",
                LocalDate.now().plusDays(2), new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0)));

        Path dest = Path.of("prenotazioni_test.csv");
        sistema.esportaPrenotazioniCSV(dest);

        assertEquals(dest, esportatore.ultimaDestinazione);
        assertEquals(1, esportatore.ultimeEsportate.size());
    }
}