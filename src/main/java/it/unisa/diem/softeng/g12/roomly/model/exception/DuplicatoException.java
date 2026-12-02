package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala un tentativo di inserimento o modifica con identificativo già esistente.
 * 
 * Requisiti: RF01.x.1-2, RF03.x.1.
 */
public class DuplicatoException  extends RoomlyException{
    
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param message descrizione dell'errore da mostrare all'utente
     */
    public DuplicatoException(String message){
        super(message);
    }
    
}