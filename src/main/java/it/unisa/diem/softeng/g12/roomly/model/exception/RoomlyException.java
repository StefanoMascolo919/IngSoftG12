package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Classe base di tutte le eccezioni di dominio di ROOMLY.
 *
 * I servizi lanciano le sottoclassi; i controller le propagano alla view, che mostra il messaggio all'utente (RNF01).
 */
public class RoomlyException extends Exception{
    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Crea una nuova eccezione con un messaggio descrittivo.
     * @param message Descrizione dell'errrore da mostrare.
     */
    public RoomlyException(String message){
        super(message);
    }

    /**
     * @brief Crea una nuova eccezione con messaggio e causa originale.
     * @param message Descrizione dell'errore
     * @param cause  Eccezione sottostante che ha provocato l'errore
     */
    public RoomlyException(String message, Throwable cause){
        super(message,cause);
    }
}
