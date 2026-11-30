package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala un errore di validazione sui dati inseriti dall'utente.
 */
public class ValidazioneException extends RoomlyException {
    public ValidazioneException(String message) {
        super(message);
    }
}
