package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief segnala un errore di I/O durante il caricamento, salvataggo o esportazione
 */
public class PersistenzaException extends RoomlyException{
    public PersistenzaException(String message){
        super(message);
    }
    public PersistenzaException(String message, Throwable cause){
        super(message, cause);
    }
}