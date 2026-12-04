package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.Utente;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;

/**
 * @brief Controller dedicato ad utenticazione, sessione utente e cambio password (RF09).
 * AuthController
 */
public class AuthController {
    private final SistemaRoomly sistema;

    /**
     * @brief Inizializza il controller iniettando il Facade di sistema.
     * @param sistema Istanza centrale di SistemaRoomly
     */
    public AuthController(SistemaRoomly sistema){
        this.sistema = sistema;
    }

    /**
     * @brief Verifica se l'account Operatore iniziale e'è già stato configurato (RF09.d).
     * @return true se esiste un Operatore, falase al primo avvio
     */
    public boolean esisteOperatore(){
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce la creazione dell'unico Operatore al primo avvio (RF09.d).
     * @param email E-mail istituzionale dell'Operatore.
     * @param password Password scelta in chiaro.
     * @throws ValidazioneException Se i dati inseriti non sono validi
     * @throws AutorizzazioneException Se l'Operatore esiste gia'.
     * @throws PersistenzaException SE il savataggio dell'archivio fallisce.
     */
    public void onCreaOperatoreIniziale(String email, String password)
            throws ValidazioneException, AutorizzazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce la richiesta di login da parte di Operatore o Docente (RF09.b).
     * @param email E-mail istituzionale.
     * @param password Password in chiaro.
     * @return L'Utente autenticato.
     * @throws AutorizzazioneException Se le credenziali non sono valide.
     */
    public Utente onLogin(String email, String password) throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce il logout riportando la sessione alla modalita' Studente (RF09.c).
     */
    public void onLogout() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce il cambio password del Docente attualmente autenticato (RF09.e).
     * @param passwordAttuale Password corrente.
     * @param nuovaPassword Nuova password scelta.
     * @throws AutorizzazioneException Se l'utente corrente non e' un Docente o la password attuale e' errata.
     * @throws ValidazioneException Se la nuova password non rispetta i requisiti.
     * @throws PersistenzaException Se il salvataggio dell'archivio fallisce.
     */
    public void onCambiaPasswordDocente(String passwordAttuale, String nuovaPassword)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'utente attualmente loggato (null se Studente ospite).
     * @return Utente corrente o null.
     */
    public Utente getUtenteCorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il ruolo attivo nella sessione corrente per adattare la GUI (RF09).
     * @return Ruolo corrente.
     */
    public Ruolo getRuoloCorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
