package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @brief Descrive in modo immutabile un singolo conflitto rilevato durante la verifica (RF06).
 */
public final class ConflittoPrenotazione implements Serializable {
    private static final long serialVersionUID = 1L;
    private final LocalDate data;
    private final String motivo;
    private final Prenotazione prenotazioneInConflitto;

    /**
     * @brief Crea un nuovo oggetto conflitto
     * @param data Data in cui si è verificato il conflitto
     * @param motivo Descrizione leggibile del conflitto (es. aula occupata, docente occupato, aula non disponibile).
     * @param prenotazioneInConflitto Eventuale prenotazione già esistente che causa il conflitto (null se l'aula è non disponibile).
     */
    public ConflittoPrenotazione(LocalDate data, String motivo, Prenotazione prenotazioneInConflitto){
        this.data = data;
        this.motivo = motivo;
        this.prenotazioneInConflitto = prenotazioneInConflitto;
    }

    /**
     * @brief Restituisce la data del conflitto.
     * @return Data interessata.
     */
    public LocalDate getData(){
        return data;
    }

    /**
     * @brief Restituisce la motivazione testuale del conflitto.
     * @return Messaggio descrittivo del conflitto.
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * @brief Restituisce l'eventuale prenotazione esistente in conflitto.
     * @return Prenotazione in conflitto, oppure null se il blocco dipende dall'indisponibilità dell'aula.
     */
    public Prenotazione getPrenotazione() {
        return prenotazioneInConflitto;
    }
    
    /**
     * @brief Rappresentazione testuale per i messaggi e il debug.
     * @return Una descrizione leggibile.
     */
    @Override
    public String toString() {
        if (prenotazioneInConflitto != null) {
            return data + " - " + motivo + " (" + prenotazioneInConflitto.getFasciaOraria()
                    + ", " + prenotazioneInConflitto.getDenominazione() + ")";
        }
        return data + " - " + motivo;
    }
}
