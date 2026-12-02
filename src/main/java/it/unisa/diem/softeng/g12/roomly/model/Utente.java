package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;

/**
 * @brief Classe astratta base per tutti gli utenti, anche quelli dotati di credenziali (Operatore e Docente),
 * che dovranno eeffettuare il login
 * Fattorizza e-mail istituzionale e hash della password (mai salvate in chiaro).
 * Lo Studente non eredita da questa classe perchè accede al sistema come ospite, senza login.
 * Utente
 */

public abstract class Utente implements Serializable {
    private static final long serialVersionUID = 1L;

    private String email;
    private String passwordHash;

    /**
     * @brief Inizializza le credenziali comuni di un utente autenticato
     * @param email Indirizzo e-mail istituzionale dell'utente.
     * @param passwordHash Impronta crittografica (hash) delle password.
     */
    protected Utente(String email, String passwordHash){
        this.email = email;
        this.passwordHash = passwordHash;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale
     * @return E-mail dell'utente.
     */
    public String getEmail(){
        return email;
    }

    /**
     * @brief aggiorna l'email istituzionale
     * @param email Nuova e-mail dell'utente.
     */
    public void setEmail(String email){
        this.email = email;
    }

    /**
     * @brief Restituisce l'hash della password salvata.
     * @return Stringa contenente l'hash della password.
     */
    public String getPasswordHash(){
        return passwordHash;
    }

    /**
     * @brief Aggiorna l'hash della password (es. cambio password).
     * @param passwordHash Nuovo hash della password.
     */
    public void setPasswordHash(String passwordHash){
        this.passwordHash = passwordHash;
    }

    /**
     * @brief Restituisce il ruolo associato a questo account.
     * @return Ruolo dell'utente (DOCENTE o OPERATORE)
     */
    public abstract Ruolo getRuolo(); //serve a dire che ogni sottoclasse deve sapere il proprio ruolo: ogni figlia deve scriverlo
}
