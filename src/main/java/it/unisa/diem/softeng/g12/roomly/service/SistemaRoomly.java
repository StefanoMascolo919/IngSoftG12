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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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
        this.repository = Objects.requireNonNull(repository, "Il repository è obbligatorio.");
        this.esportatore = Objects.requireNonNull(esportatore, "L'esportatore è obbligatorio.");
        this.hasher = Objects.requireNonNull(hasher, "Il PasswordHasher è obbligatorio.");
    }

    /**
     * @brief Avvia il sistema caricando l'archivio, inizializzando i gestori e aggiornando stati/scadenze (RF08.a, RF11.d, RF14).
     * @throws PersistenzaException Se il caricamento o il salvataggio dell'archivio da disco fallisce.
     */
    public void avvia() throws PersistenzaException {
        ArchivioDati caricato = repository.carica();
        this.archivio = (caricato != null) ? caricato : new ArchivioDati();

        this.auth = new ServizioAutenticazione(archivio, hasher);
        this.verificatore = new VerificatoreSovrapposizioni();
        this.gestoreDocenti = new GestoreDocenti(archivio, hasher);
        this.gestoreAule = new GestoreAule(archivio);
        this.gestorePrenotazioni = new GestorePrenotazioni(archivio, verificatore);
        this.gestoreRichieste = new GestoreRichieste(archivio, verificatore, gestorePrenotazioni);

        LocalDate oggi = LocalDate.now();
        LocalDateTime adesso = LocalDateTime.now();

        boolean auleAggiornate = gestoreAule.aggiornaStatoDisponibilita(oggi);
        int richiesteRifiutate = gestoreRichieste.rifiutaScadute(adesso);

        if (auleAggiornate || richiesteRifiutate > 0) {
            repository.salva(archivio);
        }
    }

    // ==================== AUTENTICAZIONE E SESSIONE (RF09) ====================

    /**
     * @brief Indica se l'account Operatore iniziale è già stato configurato (RF09.d).
     * @return true se esiste un Operatore, false al primo avvio.
     */
    public boolean esisteOperatore() {
        verificaAvviato();
        return auth.esisteOperatore();
    }

    /**
     * @brief Registra l'unico account Operatore al primo avvio e salva l'archivio (RF09.d).
     * @param email E-mail istituzionale dell'Operatore.
     * @param password Password iniziale in chiaro.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws AutorizzazioneException Se l'Operatore esiste già.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void creaOperatoreIniziale(String email, String password)
            throws ValidazioneException, AutorizzazioneException, PersistenzaException {
        verificaAvviato();
        auth.creaOperatoreIniziale(email, password);
        repository.salva(archivio);
    }

    /**
     * @brief Effettua il login di Operatore o Docente (RF09.b).
     * @param email E-mail istituzionale.
     * @param password Password in chiaro.
     * @return Il ruolo dell'Utente autenticato.
     * @throws AutorizzazioneException Se le credenziali non sono corrette.
     */
    public Ruolo login(String email, String password) throws AutorizzazioneException {
        verificaAvviato();
        return auth.login(email, password).getRuolo();
    }

    /**
     * @brief Termina la sessione attiva tornando alla vista Studente (RF09.c).
     */
    public void logout() {
        verificaAvviato();
        auth.logout();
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
        verificaAvviato();
        auth.cambiaPassword(passwordAttuale, nuovaPassword);
        repository.salva(archivio);
    }

    /**
     * @brief Restituisce il ruolo attivo nella sessione corrente.
     * @return Ruolo corrente (STUDENTE di default).
     */
    public Ruolo getRuoloCorrente() {
        verificaAvviato();
        return auth.getRuoloCorrente();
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
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws DuplicatoException Se codice o e-mail sono già presenti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Docente inserisciDocente(String codice, String email, String nome, String cognome, String passwordProvvisoria)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Docente creato = gestoreDocenti.inserisci(codice, email, nome, cognome, passwordProvvisoria);
        repository.salva(archivio);
        return creato;
    }

    /**
     * @brief Modifica un docente esistente (solo Operatore) e salva l'archivio (RF01.b).
     * @param codice Codice identificativo del docente.
     * @param nuovaEmail Nuova e-mail istituzionale.
     * @param nuovoNome Nuovo nome.
     * @param nuovoCognome Nuovo cognome.
     * @return Il Docente aggiornato.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi o il docente non esiste.
     * @throws DuplicatoException Se la nuova e-mail è già in uso.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Docente modificaDocente(String codice, String nuovaEmail, String nuovoNome, String nuovoCognome)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Docente aggiornato = gestoreDocenti.modifica(codice, nuovaEmail, nuovoNome, nuovoCognome);
        repository.salva(archivio);
        return aggiornato;
    }

    /**
     * @brief Calcola il riepilogo preventivo degli impatti prima di cancellare un docente (RF01.c, RNF01).
     * @param codice Codice identificativo del docente.
     * @return RiepilogoImpatti con il numero di prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se il docente non esiste.
     */
    public RiepilogoImpatti calcolaImpattiDocente(String codice)
            throws AutorizzazioneException, ValidazioneException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Docente docente = gestoreDocenti.trovaPerCodice(codice);

        FiltroPrenotazioni filtro = new FiltroPrenotazioni(null, docente.getCodiceIdentificativo(), null, null, null);
        int prenotazioniCoinvolte = gestorePrenotazioni.cercaFuture(filtro, LocalDateTime.now()).size();
        int richiesteCoinvolte = gestoreRichieste.cercaInAttesa(filtro).size();

        return new RiepilogoImpatti(prenotazioniCoinvolte, richiesteCoinvolte);
    }

    /**
     * @brief Cancella un docente, rimuove le sue prenotazioni future, rifiuta le richieste in attesa e salva (RF01.c).
     * @param codice Codice identificativo del docente.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se il docente non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cancellaDocente(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Docente docente = gestoreDocenti.trovaPerCodice(codice);

        FiltroPrenotazioni filtro = new FiltroPrenotazioni(null, docente.getCodiceIdentificativo(), null, null, null);
        gestorePrenotazioni.cancellaFuture(filtro, LocalDateTime.now());
        gestoreRichieste.rifiutaInAttesa(filtro);
        gestoreDocenti.rimuovi(docente.getCodiceIdentificativo());

        repository.salva(archivio);
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome e nome (RF02.a).
     * @return Lista ordinata di docenti.
     */
    public List<Docente> elencaDocenti() {
        verificaAvviato();
        return gestoreDocenti.elencaOrdinati();
    }

    /**
     * @brief Cerca i docenti per cognome o codice identificativo (RF02.b).
     * @param criterio Testo di ricerca parziale.
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> cercaDocenti(String criterio) {
        verificaAvviato();
        return gestoreDocenti.cerca(criterio);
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
     * @param dataRipristino Data di ripristino se lo stato è NON_DISPONIBILE, altrimenti null (RF03.x.6).
     * @return L'Aula creata.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws DuplicatoException Se esiste già un'aula con lo stesso codice.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Aula inserisciAula(String codice, String nome, String edificio, String piano, int capienza, String note, StatoAula stato, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Aula creata = gestoreAule.inserisci(codice, nome, edificio, piano, capienza, note, stato, dataRipristino, LocalDate.now());
        repository.salva(archivio);
        return creata;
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
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste o i dati non sono validi.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Aula modificaAula(String codice, String nome, String edificio, String piano, int capienza, String note)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Aula aggiornata = gestoreAule.modifica(codice, nome, edificio, piano, capienza, note);
        repository.salva(archivio);
        return aggiornata;
    }

    /**
     * @brief Calcola il riepilogo preventivo degli impatti prima di cancellare un'aula (RF03.c, RNF01).
     * @param codice Codice identificativo dell'aula.
     * @return RiepilogoImpatti con prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste.
     */
    public RiepilogoImpatti calcolaImpattiAula(String codice)
            throws AutorizzazioneException, ValidazioneException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Aula aula = gestoreAule.trovaPerCodice(codice);

        FiltroPrenotazioni filtro = new FiltroPrenotazioni(aula.getCodiceIdentificativo(), null, null, null, null);
        int prenotazioniCoinvolte = gestorePrenotazioni.cercaFuture(filtro, LocalDateTime.now()).size();
        int richiesteCoinvolte = gestoreRichieste.cercaInAttesa(filtro).size();

        return new RiepilogoImpatti(prenotazioniCoinvolte, richiesteCoinvolte);
    }

    /**
     * @brief Cancella un'aula, rimuove le prenotazioni future, rifiuta le richieste in attesa e salva (RF03.c).
     * @param codice Codice identificativo dell'aula.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void cancellaAula(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Aula aula = gestoreAule.trovaPerCodice(codice);

        FiltroPrenotazioni filtro = new FiltroPrenotazioni(aula.getCodiceIdentificativo(), null, null, null, null);
        gestorePrenotazioni.cancellaFuture(filtro, LocalDateTime.now());
        gestoreRichieste.rifiutaInAttesa(filtro);
        gestoreAule.rimuovi(aula.getCodiceIdentificativo());

        repository.salva(archivio);
    }

    /**
     * @brief Calcola il riepilogo preventivo degli impatti prima di rendere un'aula non disponibile (RF14, RNF01).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di ripristino.
     * @return RiepilogoImpatti delle prenotazioni future e richieste in attesa nel periodo.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste o la data è invalida.
     */
    public RiepilogoImpatti calcolaImpattiIndisponibilita(String codice, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        Aula aula = gestoreAule.trovaPerCodice(codice);

        LocalDate oggi = LocalDate.now();
        if (dataRipristino != null && dataRipristino.isBefore(oggi)) {
            throw new ValidazioneException("La data di ripristino non può essere antecedente a oggi.");
        }

        FiltroPrenotazioni filtro = creaFiltroIndisponibilita(aula.getCodiceIdentificativo(), oggi, dataRipristino);
        int prenotazioniCoinvolte = gestorePrenotazioni.cercaFuture(filtro, LocalDateTime.now()).size();
        int richiesteCoinvolte = gestoreRichieste.cercaInAttesa(filtro).size();

        return new RiepilogoImpatti(prenotazioniCoinvolte, richiesteCoinvolte);
    }

    /**
     * @brief Imposta un'aula come NON_DISPONIBILE applicando gli effetti a cascata e salvando l'archivio (RF14.a).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di ripristino.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste o la data non è valida.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void impostaIndisponibilitaAula(String codice, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);

        LocalDate oggi = LocalDate.now();
        gestoreAule.impostaIndisponibilita(codice, dataRipristino, oggi);

        Aula aula = gestoreAule.trovaPerCodice(codice);
        FiltroPrenotazioni filtro = creaFiltroIndisponibilita(aula.getCodiceIdentificativo(), oggi, dataRipristino);
        gestorePrenotazioni.cancellaFuture(filtro, LocalDateTime.now());
        gestoreRichieste.rifiutaInAttesa(filtro);

        repository.salva(archivio);
    }

    /**
     * @brief Ripristina manualmente la disponibilità di un'aula e salva l'archivio (RF14.b).
     * @param codice Codice identificativo dell'aula.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se l'aula non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void ripristinaDisponibilitaAula(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        gestoreAule.ripristinaDisponibilita(codice);
        repository.salva(archivio);
    }

    /**
     * @brief Restituisce l'elenco completo delle aule aggiornando eventuali ripristini automatici (RF04.a, RF14).
     * @return Lista delle aule.
     */
    public List<Aula> elencaAule() {
        verificaAvviato();
        return gestoreAule.elenca(LocalDate.now());
    }

    /**
     * @brief Cerca le aule per nome/codice e/o capienza minima (RF04.b).
     * @param testoNomeOCodice Testo di ricerca parziale (null se non filtrato).
     * @param capienzaMinima Numero minimo di posti (null se non filtrato).
     * @return Lista delle aule corrispondenti.
     */
    public List<Aula> cercaAule(String testoNomeOCodice, Integer capienzaMinima) {
        verificaAvviato();
        return gestoreAule.cerca(testoNomeOCodice, capienzaMinima, LocalDate.now());
    }

    // ==================== GESTIONE PRENOTAZIONI E CSV (RF04.c, RF05, RF07, RF12, RF13, RF15) ====================

    /**
     * @brief Inserisce una prenotazione singola (solo Operatore) e salva l'archivio (RF05.a).
     * @param codiceAula Codice dell'aula.
     * @param codiceDocente Codice del docente.
     * @param tipoAttivita Tipologia di attività.
     * @param denominazione Nome o descrizione dell'attività.
     * @param data Data della prenotazione.
     * @param fascia Fascia oraria.
     * @return La Prenotazione confermata.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti orari o aula non disponibile.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Prenotazione inserisciPrenotazioneSingola(
            String codiceAula, String codiceDocente, TipoAttivita tipoAttivita,
            String denominazione, LocalDate data, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);

        Aula aula = gestoreAule.trovaPerCodice(codiceAula);
        Docente docente = gestoreDocenti.trovaPerCodice(codiceDocente);

        Prenotazione creata = gestorePrenotazioni.inserisciSingola(
                aula, docente, tipoAttivita, denominazione, data, fascia, LocalDateTime.now());
        repository.salva(archivio);
        return creata;
    }

    /**
     * @brief Inserisce una serie di prenotazioni ricorrenti settimanali (solo Operatore) e salva (RF05.b).
     * @param codiceAula Codice dell'aula.
     * @param codiceDocente Codice del docente.
     * @param tipoAttivita Tipologia di attività.
     * @param denominazione Nome o descrizione dell'attività.
     * @param dataInizio Prima data della serie.
     * @param dataTermine Data finale inclusa della serie.
     * @param fascia Fascia oraria.
     * @return Lista delle prenotazioni create.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una data presenta conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> inserisciPrenotazioneRicorrente(
            String codiceAula, String codiceDocente, TipoAttivita tipoAttivita,
            String denominazione, LocalDate dataInizio, LocalDate dataTermine, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);

        Aula aula = gestoreAule.trovaPerCodice(codiceAula);
        Docente docente = gestoreDocenti.trovaPerCodice(codiceDocente);

        List<Prenotazione> create = gestorePrenotazioni.inserisciRicorrente(
                aula, docente, tipoAttivita, denominazione, dataInizio, dataTermine, fascia, LocalDateTime.now());
        repository.salva(archivio);
        return create;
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
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);

        Aula nuovaAula = gestoreAule.trovaPerCodice(nuovoCodiceAula);
        Docente nuovoDocente = gestoreDocenti.trovaPerCodice(nuovoCodiceDocente);

        Prenotazione aggiornata = gestorePrenotazioni.modificaOccorrenza(
                idPrenotazione, nuovaAula, nuovoDocente, nuovoTipo, nuovaDenominazione, nuovaData, nuovaFascia, LocalDateTime.now());
        repository.salva(archivio);
        return aggiornata;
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
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);

        Aula nuovaAula = gestoreAule.trovaPerCodice(nuovoCodiceAula);
        Docente nuovoDocente = gestoreDocenti.trovaPerCodice(nuovoCodiceDocente);

        List<Prenotazione> aggiornate = gestorePrenotazioni.modificaSerieFutura(
                idPrenotazione, nuovaAula, nuovoDocente, nuovoTipo, nuovaDenominazione, nuovaFascia, LocalDateTime.now());
        repository.salva(archivio);
        return aggiornate;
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
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        gestorePrenotazioni.cancellaOccorrenza(idPrenotazione);
        repository.salva(archivio);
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
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        gestorePrenotazioni.cancellaSerieFutura(idPrenotazione, LocalDateTime.now());
        repository.salva(archivio);
    }

    /**
     * @brief Consulta e filtra le prenotazioni in ordine cronologico (RF07, RF13).
     * @param filtro Criteri di filtraggio facoltativi (null per ottenere l'intero elenco).
     * @return Lista ordinata delle prenotazioni.
     */
    public List<Prenotazione> cercaPrenotazioni(FiltroPrenotazioni filtro) {
        verificaAvviato();
        return gestorePrenotazioni.cerca(filtro);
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
        verificaAvviato();
        return gestorePrenotazioni.cercaAuleLibere(data, fascia, capienzaMinima, LocalDate.now());
    }

    /**
     * @brief Esporta l'elenco completo delle prenotazioni in formato CSV (solo Operatore, RF15).
     * @param destinazione Percorso del file CSV di destinazione.
     * @throws AutorizzazioneException Se il ruolo corrente non è Operatore.
     * @throws PersistenzaException Se si verifica un errore durante la scrittura del file.
     */
    public void esportaPrenotazioniCSV(Path destinazione) throws AutorizzazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        esportatore.esporta(gestorePrenotazioni.elencaTutte(), destinazione);
    }

    // ==================== GESTIONE RICHIESTE DOCENTI (RF10, RF11) ====================

    /**
     * @brief Invia una richiesta di prenotazione per conto del Docente autenticato e salva l'archivio (RF10).
     * @param codiceAula Codice dell'aula richiesta.
     * @param tipoAttivita Tipologia di attività.
     * @param denominazione Nome o descrizione dell'attività.
     * @param dataInizio Data della prenotazione o prima occorrenza.
     * @param dataTermineRicorrenza Data di fine ricorrenza (null se richiesta singola).
     * @param fascia Fascia oraria richiesta.
     * @return La RichiestaPrenotazione creata in stato IN_ATTESA.
     * @throws AutorizzazioneException Se l'utente corrente non è un Docente autenticato.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti orari o aula non disponibile.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public RichiestaPrenotazione inviaRichiesta(
            String codiceAula, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermineRicorrenza, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        verificaAvviato();
        Docente docenteCorrente = auth.richiediDocenteCorrente();
        Aula aula = gestoreAule.trovaPerCodice(codiceAula);

        RichiestaPrenotazione creata = gestoreRichieste.inviaRichiesta(
                aula, docenteCorrente, tipoAttivita, denominazione,
                dataInizio, dataTermineRicorrenza, fascia, LocalDateTime.now());
        repository.salva(archivio);
        return creata;
    }

    /**
     * @brief Approva una richiesta in attesa (solo Operatore), crea le prenotazioni e salva (RF11.b).
     * @param idRichiesta ID della richiesta.
     * @return Lista delle prenotazioni create.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se la richiesta non esiste, non è in attesa o è scaduta.
     * @throws ConflittoPrenotazioneException Se nel frattempo è insorto un conflitto.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> approvaRichiesta(String idRichiesta)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);

        List<Prenotazione> create = gestoreRichieste.approva(idRichiesta, LocalDateTime.now());
        repository.salva(archivio);
        return create;
    }

    /**
     * @brief Rifiuta manualmente una richiesta in attesa (solo Operatore) e salva (RF11.c).
     * @param idRichiesta ID della richiesta.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     * @throws ValidazioneException Se la richiesta non esiste o non è in attesa.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void rifiutaRichiesta(String idRichiesta)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        gestoreRichieste.rifiuta(idRichiesta);
        repository.salva(archivio);
    }

    /**
     * @brief Restituisce le richieste in attesa di approvazione (solo Operatore, RF11).
     * @return Lista delle richieste in stato IN_ATTESA.
     * @throws AutorizzazioneException Se il ruolo corrente non è OPERATORE.
     */
    public List<RichiestaPrenotazione> elencaRichiesteInAttesa() throws AutorizzazioneException {
        verificaAvviato();
        auth.richiediRuolo(Ruolo.OPERATORE);
        return gestoreRichieste.elencaInAttesa();
    }

    /**
     * @brief Restituisce le richieste inviate dal Docente attualmente autenticato (RF10).
     * @return Lista delle richieste del Docente loggato.
     * @throws AutorizzazioneException Se l'utente corrente non è un Docente autenticato.
     */
    public List<RichiestaPrenotazione> elencaRichiesteDocente() throws AutorizzazioneException {
        verificaAvviato();
        Docente docenteCorrente = auth.richiediDocenteCorrente();
        return gestoreRichieste.elencaPerDocente(docenteCorrente.getCodiceIdentificativo());
    }

    // ==================== HELPER PRIVATI ====================

    private void verificaAvviato() {
        if (archivio == null) {
            throw new IllegalStateException("SistemaRoomly non ancora avviato. Invocare avvia() prima di operare.");
        }
    }

    private FiltroPrenotazioni creaFiltroIndisponibilita(String codiceAula, LocalDate oggi, LocalDate dataRipristino) {
        LocalDate dataA = (dataRipristino != null) ? dataRipristino.minusDays(1) : null;
        return new FiltroPrenotazioni(codiceAula, null, oggi, dataA, null);
    }
}