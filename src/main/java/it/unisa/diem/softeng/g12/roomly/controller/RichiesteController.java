package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.time.LocalDate;
import java.util.List;
/**
 * @brief Controller per il workflow delle richieste di prenotazioni dei docenti (RF10, RF11).
 * RichiesteController
 */
public class RichiesteController {
    private final SistemaRoomly sistema;

    /**
     * @brief Inizializza il controller iniettando il Facade di sistema.
     * @param sistema Istanza centrale di SistemaRoomly.
     */
    public RichiesteController(SistemaRoomly sistema){
        this.sistema = sistema;
    }

    /**
     * @brief Gestisce l'invio di una richiesta di prenotazione da parte del Docente autenticato (RF10).
     * @param codiceAula Codice dell'aula richiesta.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Denominazione dell'attivita'.
     * @param dataInizio Data della prenotazione o prima occorrenza.
     * @param dataTermineRicorrenza Data finale della ricorrenza (null se singola).
     * @param fascia Fascia oraria richiesta.
     * @return La RichiestaPrenotazione registrata in stato IN_ATTESA.
     * @throws AutorizzazioneException Se l'utente corrente non e' un Docente.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti o aula non disponibile.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public RichiestaPrenotazione onInviaRichiesta(
            String codiceAula, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermineRicorrenza, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce l'approvazione di una richiesta in attesa da parte dell'Operatore (RF11.a).
     * @param idRichiesta ID della richiesta da approvare.
     * @return Lista delle prenotazioni confermate create.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se la richiesta non esiste, non e' in attesa o e' scaduta.
     * @throws ConflittoPrenotazioneException Se nel frattempo e' insorto un conflitto.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> onApprovaRichiesta(String idRichiesta)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce il rifiuto manuale di una richiesta in attesa da parte dell'Operatore (RF11.b).
     * @param idRichiesta ID della richiesta da rifiutare.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se la richiesta non esiste o non e' in attesa.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public void onRifiutaRichiesta(String idRichiesta)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Carica l'elenco delle richieste in stato IN_ATTESA per la vista Operatore (RF11).
     * @return Lista delle richieste in attesa.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     */
    public List<RichiestaPrenotazione> caricaRichiesteInAttesa() throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Carica le richieste inviate dal Docente attualmente loggato (RF10).
     * @return Lista delle richieste del Docente corrente.
     * @throws AutorizzazioneException Se l'utente corrente non e' un Docente.
     */
    public List<RichiestaPrenotazione> caricaRichiesteDocenteCorrente() throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
