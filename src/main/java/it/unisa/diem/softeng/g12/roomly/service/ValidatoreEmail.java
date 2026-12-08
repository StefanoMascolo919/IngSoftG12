package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.util.regex.Pattern;

/**
 * @brief Classe di supporto interna al package service per la validazione e normalizzazione delle e-mail.
 */
final class ValidatoreEmail {

    // Accetta: testo + "@" + dominio + "." + estensione, senza spazi
    private static final Pattern PATTERN_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private ValidatoreEmail() {
        // Impedisce di creare oggetti di questa classe (si usano solo i metodi statici)
    }

    /**
     * @brief Ripulisce e controlla il formato di un indirizzo e-mail.
     * @param email E-mail inserita dall'utente.
     * @return E-mail normalizzata (senza spazi ai bordi e tutta minuscola).
     * @throws ValidazioneException Se l'e-mail è nulla, vuota o malformata.
     */
    static String normalizzaEValida(String email) throws ValidazioneException {
        if (email == null) {
            throw new ValidazioneException("L'e-mail è obbligatoria.");
        }
        String normalizzata = email.trim().toLowerCase();
        if (!PATTERN_EMAIL.matcher(normalizzata).matches()) {
            throw new ValidazioneException("Formato e-mail non valido: " + email);
        }
        return normalizzata;
    }

    /**
     * @brief Normalizza l'e-mail per i confronti (es. durante il login) senza lanciare eccezioni.
     * @param email E-mail inserita.
     * @return E-mail senza spazi ai bordi e in minuscolo, oppure stringa vuota se email è null.
     */
    static String normalizza(String email) {
        return (email == null) ? "" : email.trim().toLowerCase();
    }
}