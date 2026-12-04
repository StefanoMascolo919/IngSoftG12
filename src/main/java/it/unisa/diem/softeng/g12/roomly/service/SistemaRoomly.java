package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.persistence.PasswordHasher;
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
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.DuplicatoException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.ArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatorePrenotazioni;
import it.unisa.diem.softeng.g12.roomly.persistence.PasswordHasher;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Facade centrale di ROOMLY: punto d'ingresso unico per il livello controller.
 *
 * Coordina autenticazione e permessi (RNF02), orchestra i gestori di dominio nelle operazioni
 * trasversali (cascate) e garantisce la persistenza automatica dopo ogni modifica (RF08).
 */
public class SistemaRoomly {

    private final ArchivioRepository repository;
    private final EsportatorePrenotazioni esportatore;
    private final PasswordHasher hasher;

    private ArchivioDati archivio;
    private ServizioAutenticazione auth;
    private VerificatoreSovrapposizioni verificatore;
    private GestoreDocenti gestoreDocenti;
    private GestoreAule gestoreAule;
    private GestorePrenotazioni gestorePrenotazioni;
    private GestoreRichieste gestoreRichieste;

    /**
     * @brief Crea il Facade iniettando le astrazioni di persistenza, esportazione e hashing.
     * @param repository Repository per il caricamento e il salvataggio dell'archivio.
     * @param esportatore Componente per l'esportazione dell'elenco prenotazioni (es. CSV).
     * @param hasher Componente per l'hashing crittografico delle password.
     */
    public SistemaRoomly(
            ArchivioRepository repository,
            EsportatorePrenotazioni esportatore,
            PasswordHasher hasher) {
        this.repository = repository;
        this.esportatore = esportatore;
        this.hasher = hasher;
    }

    /**
     * @brief Avvia il sistema caricando l'archivio, inizializzando i gestori e aggiornando stati/scadenze (RF08.a, RF11.d, RF14).
     * @throws PersistenzaException Se il caricamento dell'archivio da disco fallisce.
     */
    public void avvia() throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ==================== AUTENTICAZIONE E SESSIONE (RF09) ====================

    /**
     * @brief Indica se l'account Operatore iniziale e' gia' stato configurato (RF09.d).
     * @return true se esiste un Operatore, false al primo avvio.
     */
    public boolean esisteOperatore() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'unico account Operatore al primo avvio e salva l'archivio (RF09.d).
     * @param email E-mail istituzionale dell'Operatore.
     * @param password Password iniziale in chiaro.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws AutorizzazioneException Se l'Operatore esiste gia'.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void creaOperatoreIniziale(String email, String password)
            throws ValidazioneException, AutorizzazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Effettua il login di Operatore o Docente (RF09.b).
     * @param email E-mail istituzionale.
     * @param password Password in chiaro.
     * @return Il ruolo dell'Utente autenticato.
     * @throws AutorizzazioneException Se le credenziali non sono corrette.
     */
    public Ruolo login(String email, String password) throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Termina la sessione attiva tornando alla vista Studente (RF09.c).
     */
    public void logout() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Consente al Docente o all'Operatore loggato di cambiare la propria password salvando poi l'archivio (RF09.e).
     * @param passwordAttuale Password corrente.
     * @param nuovaPassword Nuova password scelta.
     * @throws AutorizzazioneException Se nessun utente è autenticato o la password attuale è errata.
     * @throws ValidazioneException Se la nuova password non è valida.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cambiaPassword(String passwordAttuale, String nuovaPassword)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il ruolo attivo nella sessione corrente.
     * @return Ruolo corrente (STUDENTE di default).
     */
    public Ruolo getRuoloCorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ==================== GESTIONE DOCENTI (RF01, RF02) ====================

    /**
     * @brief Inserisce un nuovo docente (solo Operatore) e salva l'archivio (RF01.a).
     * @param codice Codice identificativo univoco.
     * @param email E-mail istituzionale.
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * @param passwordProvvisoria Password provvisoria.
     * @return Il Docente creato.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws DuplicatoException Se codice o e-mail sono gia' presenti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Docente inserisciDocente(String codice, String email, String nome, String cognome, String passwordProvvisoria)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica un docente esistente (solo Operatore) e salva l'archivio (RF01.b).
     * @param codice Codice identificativo del docente.
     * @param nuovaEmail Nuova e-mail istituzionale.
     * @param nuovoNome Nuovo nome.
     * @param nuovoCognome Nuovo cognome.
     * @return Il Docente aggiornato.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi o il docente non esiste.
     * @throws DuplicatoException Se la nuova e-mail e' gia' in uso.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Docente modificaDocente(String codice, String nuovaEmail, String nuovoNome, String nuovoCognome)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola il riepilogo preventivo degli impatti prima di cancellare un docente (RF01.c, RNF01).
     * @param codice Codice identificativo del docente.
     * @return RiepilogoImpatti con il numero di prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se il docente non esiste.
     */
    public RiepilogoImpatti calcolaImpattiDocente(String codice)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella un docente, rimuove le sue prenotazioni future, rifiuta le richieste in attesa e salva (RF01.c).
     * @param codice Codice identificativo del docente.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se il docente non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cancellaDocente(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome e nome (RF02.a).
     * @return Lista ordinata di docenti.
     */
    public List<Docente> elencaDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti per cognome o codice identificativo (RF02.b).
     * @param criterio Testo di ricerca parziale.
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> cercaDocenti(String criterio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ==================== GESTIONE AULE (RF03, RF04, RF14) ====================

    /**
     * @brief Inserisce una nuova aula (solo Operatore) e salva l'archivio (RF03.a).
     * @param codice Codice identificativo univoco.
     * @param nome Nome dell'aula.
     * @param edificio Edificio.
     * @param piano Piano.
     * @param capienza Capienza massima.
     * @param note Note o dotazioni tecniche facoltative.
     * @param stato Stato iniziale scelto dall'Operatore (RF03.x.5).
     * @param dataRipristino Data di ripristino se lo stato é NON_DISPONIBILE, altrimenti null (RF03.x.6).
     * @return L'Aula creata.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws DuplicatoException Se esiste gia' un'aula con lo stesso codice.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Aula inserisciAula(String codice, String nome, String edificio, String piano, int capienza, String note, StatoAula stato, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica un'aula esistente (solo Operatore) e salva l'archivio (RF03.b).
     * @param codice Codice identificativo dell'aula.
     * @param nome Nuovo nome.
     * @param edificio Nuovo edificio.
     * @param piano Nuovo piano.
     * @param capienza Nuova capienza.
     * @param note Nuove note o dotazioni.
     * @return L'Aula aggiornata.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste o i dati non sono validi.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Aula modificaAula(String codice, String nome, String edificio, String piano, int capienza, String note)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola il riepilogo preventivo degli impatti prima di cancellare un'aula (RF03.c, RNF01).
     * @param codice Codice identificativo dell'aula.
     * @return RiepilogoImpatti con prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste.
     */
    public RiepilogoImpatti calcolaImpattiAula(String codice)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella un'aula, rimuove le prenotazioni future, rifiuta le richieste in attesa e salva (RF03.c).
     * @param codice Codice identificativo dell'aula.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cancellaAula(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola il riepilogo preventivo degli impatti prima di rendere un'aula non disponibile (RF14, RNF01).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di ripristino.
     * @return RiepilogoImpatti delle prenotazioni future e richieste in attesa nel periodo.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste o la data e' invalida.
     */
    public RiepilogoImpatti calcolaImpattiIndisponibilita(String codice, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta un'aula come NON_DISPONIBILE applicando gli effetti a cascata e salvando l'archivio (RF14.a).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di ripristino.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste o la data non e' valida.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void impostaIndisponibilitaAula(String codice, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina manualmente la disponibilita' di un'aula e salva l'archivio (RF14.b).
     * @param codice Codice identificativo dell'aula.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void ripristinaDisponibilitaAula(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco completo delle aule aggiornando eventuali ripristini automatici (RF04.a, RF14).
     * @return Lista delle aule.
     */
    public List<Aula> elencaAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule per nome/codice e/o capienza minima (RF04.b).
     * @param testoNomeOCodice Testo di ricerca parziale (null se non filtrato).
     * @param capienzaMinima Numero minimo di posti (null se non filtrato).
     * @return Lista delle aule corrispondenti.
     */
    public List<Aula> cercaAule(String testoNomeOCodice, Integer capienzaMinima) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ==================== GESTIONE PRENOTAZIONI E CSV (RF04.c, RF05, RF07, RF12, RF13, RF15) ====================

    /**
     * @brief Inserisce una prenotazione singola (solo Operatore) e salva l'archivio (RF05.a).
     * @param codiceAula Codice dell'aula.
     * @param codiceDocente Codice del docente.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param data Data della prenotazione.
     * @param fascia Fascia oraria.
     * @return La Prenotazione confermata.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti orari o aula non disponibile.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Prenotazione inserisciPrenotazioneSingola(
            String codiceAula, String codiceDocente, TipoAttivita tipoAttivita,
            String denominazione, LocalDate data, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una serie di prenotazioni ricorrenti settimanali (solo Operatore) e salva (RF05.b).
     * @param codiceAula Codice dell'aula.
     * @param codiceDocente Codice del docente.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param dataInizio Prima data della serie.
     * @param dataTermine Data finale inclusa della serie.
     * @param fascia Fascia oraria.
     * @return Lista delle prenotazioni create.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una data presenta conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> inserisciPrenotazioneRicorrente(
            String codiceAula, String codiceDocente, TipoAttivita tipoAttivita,
            String denominazione, LocalDate dataInizio, LocalDate dataTermine, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica una sola occorrenza (solo Operatore) e salva l'archivio (RF12).
     * @param idPrenotazione ID della prenotazione.
     * @param nuovoCodiceAula Codice della nuova aula.
     * @param nuovoCodiceDocente Codice del nuovo docente.
     * @param nuovoTipo Nuova tipologia di attività.
     * @param nuovaDenominazione Nuova denominazione.
     * @param nuovaData Nuova data.
     * @param nuovaFascia Nuova fascia oraria.
     * @return La prenotazione modificata.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se la prenotazione o i nuovi dati non sono validi.
     * @throws ConflittoPrenotazioneException Se la modifica causa conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Prenotazione modificaOccorrenza(
            String idPrenotazione, String nuovoCodiceAula, String nuovoCodiceDocente,
            TipoAttivita nuovoTipo, String nuovaDenominazione, LocalDate nuovaData, FasciaOraria nuovaFascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica tutte le occorrenze future di una serie (solo Operatore) e salva l'archivio (RF12).
     * @param idPrenotazione ID di un'occorrenza della serie.
     * @param nuovoCodiceAula Codice della nuova aula.
     * @param nuovoCodiceDocente Codice del nuovo docente.
     * @param nuovoTipo Nuova tipologia di attività.
     * @param nuovaDenominazione Nuova denominazione.
     * @param nuovaFascia Nuova fascia oraria.
     * @return Le occorrenze modificate.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se la prenotazione non esiste o non fa parte di una serie.
     * @throws ConflittoPrenotazioneException Se almeno un'occorrenza sarebbe in conflitto.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> modificaSerieFutura(
            String idPrenotazione, String nuovoCodiceAula, String nuovoCodiceDocente,
            TipoAttivita nuovoTipo, String nuovaDenominazione, FasciaOraria nuovaFascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella una sola prenotazione (solo Operatore) e salva l'archivio (RF05.c).
     * @param idPrenotazione ID della prenotazione.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se la prenotazione non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cancellaOccorrenza(String idPrenotazione)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella tutte le occorrenze future di una serie (solo Operatore) e salva l'archivio (RF05.d).
     * @param idPrenotazione ID di un'occorrenza della serie.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se la prenotazione non esiste o non fa parte di una serie.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cancellaSerieFutura(String idPrenotazione)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Consulta e filtra le prenotazioni in ordine cronologico (RF07, RF13).
     * @param filtro Criteri di filtraggio facoltativi (null per ottenere l'intero elenco).
     * @return Lista ordinata delle prenotazioni.
     */
    public List<Prenotazione> cercaPrenotazioni(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule disponibili e libere in una data e fascia oraria (RF04.c).
     * @param data Giorno richiesto.
     * @param fascia Fascia oraria richiesta.
     * @param capienzaMinima Capienza minima richiesta (null se non filtrata).
     * @return Lista delle aule libere.
     * @throws ValidazioneException Se data o fascia non sono valide.
     */
    public List<Aula> cercaAuleLibere(LocalDate data, FasciaOraria fascia, Integer capienzaMinima)
            throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Esporta l'elenco completo delle prenotazioni in formato CSV (solo Operatore, RF15).
     * @param destinazione Percorso del file CSV di destinazione.
     * @throws AutorizzazioneException Se il ruolo corrente non è Operatore.
     * @throws PersistenzaException Se si verifica un errore durante la scrittura del file.
     */
    public void esportaPrenotazioniCSV(Path destinazione) throws AutorizzazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ==================== GESTIONE RICHIESTE DOCENTI (RF10, RF11) ====================

    /**
     * @brief Invia una richiesta di prenotazione per conto del Docente autenticato e salva l'archivio (RF10).
     * @param codiceAula Codice dell'aula richiesta.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param dataInizio Data della prenotazione o prima occorrenza.
     * @param dataTermineRicorrenza Data di fine ricorrenza (null se richiesta singola).
     * @param fascia Fascia oraria richiesta.
     * @return La RichiestaPrenotazione creata in stato IN_ATTESA.
     * @throws AutorizzazioneException Se l'utente corrente non e' un Docente autenticato.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti orari o aula non disponibile.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public RichiestaPrenotazione inviaRichiesta(
            String codiceAula, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermineRicorrenza, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Approva una richiesta in attesa (solo Operatore), crea le prenotazioni e salva (RF11.a).
     * @param idRichiesta ID della richiesta.
     * @return Lista delle prenotazioni create.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se la richiesta non esiste, non e' in attesa o e' scaduta.
     * @throws ConflittoPrenotazioneException Se nel frattempo e' insorto un conflitto.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> approvaRichiesta(String idRichiesta)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rifiuta manualmente una richiesta in attesa (solo Operatore) e salva (RF11.b).
     * @param idRichiesta ID della richiesta.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     * @throws ValidazioneException Se la richiesta non esiste o non e' in attesa.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void rifiutaRichiesta(String idRichiesta)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le richieste in attesa di approvazione (solo Operatore, RF11).
     * @return Lista delle richieste in stato IN_ATTESA.
     * @throws AutorizzazioneException Se il ruolo corrente non e' OPERATORE.
     */
    public List<RichiestaPrenotazione> elencaRichiesteInAttesa() throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le richieste inviate dal Docente attualmente autenticato (RF10).
     * @return Lista delle richieste del Docente loggato.
     * @throws AutorizzazioneException Se l'utente corrente non e' un Docente autenticato.
     */
    public List<RichiestaPrenotazione> elencaRichiesteDocente() throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }
}