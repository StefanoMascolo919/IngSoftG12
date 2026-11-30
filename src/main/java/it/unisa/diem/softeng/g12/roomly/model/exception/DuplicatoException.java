package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala un tentativo di inserimento o modifica con identificativo già esistente
 */
public class DuplicatoException  extends RoomlyException{
    public DuplicatoException(String message){
        super(message);
    }
    
}