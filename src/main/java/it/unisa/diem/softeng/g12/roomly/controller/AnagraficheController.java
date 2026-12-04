package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.RiepilogoImpatti;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.DuplicatoException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Controller per la gestione anagrafica di Cocenti e Aule e delle indisponibilita' (RF01-RF04, RF14).
 * AnagraficheController
 */
public class AnagraficheController {
    private final SistemaRoomly sistema;

    /**
     * @brief Inizializza il controller iniettando il Facade di sistema.
     * @param sistema Istanza centrla di SistemaRoomly.
     */
    public AnagraficheController(SistemaRoomly sistema){
        this.sistema = sistema;
    }

    // DOCENTI (RF01, RF02)

    /**
     * @brief Gestisce l'inserimento di un nuovo docente da parte dell'Operatore (RF01.a).
     * @param codice Codice identificativo univoco.
     * @param email E-mail istituzionale.
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * @param passwordProvvisoria Password provvisoria.
     * @return Il Docente creato.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se i campi inseriti non sono validi.
     * @throws DuplicatoException Se codice o e-mail risultano gia' presenti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Docente onInserisciDocente(
            String codice, String email, String nome, String cognome, String passwordProvvisoria)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce la modifica dei dati di un docente esistente (RF01.b).
     * @param codice Codice identificativo immutabile del docente.
     * @param nuovaEmail Nuova e-mail istituzionale.
     * @param nuovoNome Nuovo nome.
     * @param nuovoCognome Nuovo cognome.
     * @return Il Docente aggiornato.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se il docente non esiste o i dati non sono validi.
     * @throws DuplicatoException Se la nuova e-mail e' gia' in uso.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Docente onModificaDocente(String codice, String nuovaEmail, String nuovoNome, String nuovoCognome)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Recupera il riepilogo impatti da mostrare nel dialog di conferma prima di eliminare un docente (RF01.c, RNF01).
     * @param codice Codice identificativo del docente.
     * @return RiepilogoImpatti con prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se il docente non esiste.
     */
    public RiepilogoImpatti calcolaImpattiCancellazioneDocente(String codice)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conferma ed esegue la cancellazione a cascata di un docente (RF01.c).
     * @param codice Codice identificativo del docente.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se il docente non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void onConfermaCancellaDocente(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco dei docenti ordinati per la tabella della vista (RF02.a).
     * @return Lista ordinata di docenti.
     */
    public List<Docente> caricaDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtra i docenti per cognome o codice identificativo (RF02.b).
     * @param criterio Testo di ricerca parziale.
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> onCercaDocenti(String criterio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // AULE (RF03, RF04, RF14)

    /**
     * @brief Gestisce l'inserimento di una nuova aula (RF03.a).
     * @param codice Codice identificativo univoco.
     * @param nome Nome dell'aula.
     * @param edificio Edificio.
     * @param piano Piano.
     * @param capienza Capienza massima.
     * @param note Note o dotazioni tecniche facoltative.
     * @return L'Aula creata.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws DuplicatoException Se esiste gia' un'aula con lo stesso codice.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Aula onInserisciAula(
            String codice, String nome, String edificio, String piano, int capienza, String note)
            throws AutorizzazioneException, ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce la modifica dei dati di un'aula esistente (RF03.b).
     * @param codice Codice identificativo immutabile dell'aula.
     * @param nome Nuovo nome.
     * @param edificio Nuovo edificio.
     * @param piano Nuovo piano.
     * @param capienza Nuova capienza.
     * @param note Nuove note o dotazioni.
     * @return L'Aula aggiornata.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se l'aula non esiste o i dati non sono validi.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Aula onModificaAula(
            String codice, String nome, String edificio, String piano, int capienza, String note)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Recupera il riepilogo impatti prima di eliminare un'aula (RF03.c, RNF01).
     * @param codice Codice identificativo dell'aula.
     * @return RiepilogoImpatti con prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se l'aula non esiste.
     */
    public RiepilogoImpatti calcolaImpattiCancellazioneAula(String codice)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conferma ed esegue la cancellazione a cascata di un'aula (RF03.c).
     * @param codice Codice identificativo dell'aula.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se l'aula non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void onConfermaCancellaAula(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Recupera il riepilogo impatti prima di impostare un'aula come NON_DISPONIBILE (RF14, RNF01).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di ripristino.
     * @return RiepilogoImpatti delle prenotazioni future e richieste in attesa coinvolte.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se l'aula non esiste o la data non e' valida.
     */
    public RiepilogoImpatti calcolaImpattiIndisponibilitaAula(String codice, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conferma e applica lo stato NON_DISPONIBILE a un'aula (RF14.a).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di ripristino.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se l'aula non esiste o la data non e' valida.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void onConfermaIndisponibilitaAula(String codice, LocalDate dataRipristino)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina manualmente lo stato DISPONIBILE di un'aula (RF14.b).
     * @param codice Codice identificativo dell'aula.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se l'aula non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void onRipristinaDisponibilitaAula(String codice)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le aule censite per la tabella della vista (RF04.a).
     * @return Lista delle aule.
     */
    public List<Aula> caricaAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtra le aule per nome/codice e/o capienza minima (RF04.b).
     * @param testoNomeOCodice Testo di ricerca parziale (null se non filtrato).
     * @param capienzaMinima Capienza minima richiesta (null se non filtrata).
     * @return Lista delle aule corrispondenti.
     */
    public List<Aula> onCercaAule(String testoNomeOCodice, Integer capienzaMinima) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
