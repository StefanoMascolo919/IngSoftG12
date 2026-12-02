package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala un dato non valido inserito dall'utente: campo obbligatorio mancante, e-mail non valida,
 * capienza non positiva, data o ora già passata, inizio non precedente alla fine.
 *
 * Requisiti: RF01, RF03, RF05, RF10, RF14.
 */
public class ValidazioneException extends RoomlyException {
    
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param message descrizione dell'errore da mostrare all'utente
     */
    public ValidazioneException(String message) {
        super(message);
    }
}
