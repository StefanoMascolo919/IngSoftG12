package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala un errore di I/O durante il caricamento, salvataggio o esportazione.
 * 
 * Requisiti: RF08, RF15, RNF03.
 */
public class PersistenzaException extends RoomlyException{
    
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param message descrizione dell'errore
     */
    public PersistenzaException(String message){
        super(message);
    }
    
    /**
     * @brief Crea l'eccezione con la causa originale.
     * @param message descrizione dell'errore
     * @param cause eccezione di I/O che ha provocato l'errore
     */    
    public PersistenzaException(String message, Throwable cause){
        super(message, cause);
    }
}