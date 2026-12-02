package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala credenziali errate, password attuale non valida o un'operazione non permessa al ruolo corrente.
 *
 * Requisiti: RF09, RNF02.
 */
public class AutorizzazioneException extends RoomlyException{
    
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param message descrizione dell'errore da mostrare all'utente
     */
    public AutorizzazioneException(String message){
        super(message);
    }
}