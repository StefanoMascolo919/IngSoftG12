package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Classe base di tutte le eccezioni di dominio di ROOMLY. 
 */
public class RoomlyException extends Exception{
    /**
     * @brief Crea una nuova eccezzione con un messaggio descrittivo.
     * @param message Descrizione dell'errrore da mostrare o loggare.
     */
    public RoomlyException(String message) {
        super(message);
    }

    /**
     * @brief Crea una nuova eccezione con messaggio e causa originale.
     * @param message Descrizione dell'errore
     * @param cause  Eccezione sottostante che ha provocato l'errore
     */
    public RoomlyException(String message, Throwable cause){
        super(message,cause);    }
}
