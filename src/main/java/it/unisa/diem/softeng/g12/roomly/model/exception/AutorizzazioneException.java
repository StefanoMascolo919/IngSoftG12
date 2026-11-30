package it.unisa.diem.softeng.g12.roomly.model.exception;
/**
 * @brief Segnala credenziali non valide o accesso negato per il ruolo corrente
 */
public class AutorizzazioneException extends RoomlyException{
    public AutorizzazioneException(String message){
        super(message);
    }
}