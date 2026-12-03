package it.unisa.diem.softeng.g12.roomly.model.exception;

import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import java.util.Collections;
import java.util.List;

/**
 * @brief Eccezione lanciata quando una prenotazione o richiesta presenta conflitti orari o aula non disponibile (RF06).
 * ConflittoPrenotazioneException
 */
public class ConflittoPrenotazioneException extends RoomlyException {
    private static final long serialVersionUID = 1L;
    private final List<ConflittoPrenotazione> conflitti;

    /**
     * @brief Crea una nuova eccezione con messaggio descrittivo ed elenco dei conflitti rilevati.
     * @param message Messaggio sintetico dell'errore.
     * @param conflitti Lista dei conflitti riscontrati sulle date richieste.
     */
    public ConflittoPrenotazioneException(String message, List<ConflittoPrenotazione> conflitti){
        super(message);
        this.conflitti = (conflitti == null)            //Se chi crea l'eccezione passa null
            ? Collections.emptyList()                   //salva una lista vuota e non modificabile, per evitare crash di NullPointerException
            : Collections.unmodifiableList(conflitti);  //altrimenti avvolge la lista in la sola lettura e la salva nell'eccezione this.conflitti
    }

    /**
     * @brief Restituisce la lista immutabile dei conflitti rilevati.
     * @return Lista di ConflittoPrenotazione.
     */
    public List<ConflittoPrenotazione> getConflitti(){
        return conflitti;
    }
}
