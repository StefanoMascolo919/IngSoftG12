package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.exception.RoomlyException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;

/**
 * @brief Comandi di accesso: primo avvio, login, logout e cambio password (RF09).
 *
 * Come tutti i controller conosce solo SistemaRoomly e non conosce la view:
 * restituisce un risultato o lancia un'eccezione, e la view si aggiorna da sola.
 */
public class AuthController {

    private final SistemaRoomly sistema;

    /**
     * @brief Crea il controller.
     * @param sistema facciata del package service
     */
    public AuthController(SistemaRoomly sistema) {
        this.sistema = sistema;
    }

    /**
     * @brief Indica se è il primo avvio, cioè se l'Operatore non esiste ancora (RF09.d).
     * @return true se la view deve chiedere i dati dell'Operatore
     */
    public boolean onPrimoAvvio() {
        return !sistema.esisteOperatore();
    }

    /**
     * @brief Crea l'account Operatore al primo avvio (RF09.d).
     * @param email e-mail inserita
     * @param password password inserita
     * @throws RoomlyException se i dati non sono validi o il salvataggio non riesce
     */
    public void onCreaOperatore(String email, String password) throws RoomlyException {
        sistema.creaOperatoreIniziale(email, password);
    }

    /**
     * @brief Esegue il login (RF09.b).
     * @param email e-mail inserita
     * @param password password inserita
     * @return il ruolo dell'utente autenticato
     * @throws RoomlyException se le credenziali sono errate
     */
    public Ruolo onLogin(String email, String password) throws RoomlyException {
        return sistema.login(email, password);
    }

    /**
     * @brief Esegue il logout e torna alla vista Studente (RF09.c).
     */
    public void onLogout() {
        sistema.logout();
    }

    /**
     * @brief Cambia la password dell'utente autenticato (RF09.e).
     * @param attuale password attuale
     * @param nuova nuova password
     * @throws RoomlyException se la password attuale è errata o la nuova non è valida
     */
    public void onCambiaPassword(String attuale, String nuova) throws RoomlyException {
        sistema.cambiaPassword(attuale, nuova);
    }

    /**
     * @brief Restituisce il ruolo attivo nella sessione corrente.
     * @return ruolo corrente (STUDENTE di default)
     */
    public Ruolo getRuoloCorrente() {
        return sistema.getRuoloCorrente();
    }
}