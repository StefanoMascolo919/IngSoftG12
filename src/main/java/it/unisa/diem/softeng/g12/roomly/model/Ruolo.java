package it.unisa.diem.softeng.g12.roomly.model;
/**
 * @brief Rappresenta i ruoli utente previsti dal sistema.
 *
 * Definisce i profili di accesso:
 * - STUDENTE: accesso ospite in sola lettura, senza login;
 * - DOCENTE: utente autenticato che può consultare e inviare richieste;
 * - OPERATORE: amministratore unico che gestisce anagrafiche, prenotazioni e richieste.
 */

public enum Ruolo {
    /** Utente ospite in sola lettura (nessuna autenticazione richiesta). */
    STUDENTE,
    /** Docente (richiede autenticazione). */
    DOCENTE,
    /** Operatore di dipartimento (es. Segretario) con privilegi amministrativi. */
    OPERATORE;
}