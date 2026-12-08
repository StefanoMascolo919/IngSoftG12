package it.unisa.diem.softeng.g12.roomly.model;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;
/**
 * @brief Rappresenta una fascia oraria giornaliera [oraInizio, oraFine].
 * 
 * Classe immutabile (Value Object) condivisa da Prenotazione e RichiestaPrenotazione.
 * Garantisce che oraInizio preceda oraFine e gestisce il controllo di sovrapposizione
 * ammettendo fasce consecutive (es. 9:00-11:00 e 11:00-13:00)
 */
public final class FasciaOraria implements Serializable, Comparable<FasciaOraria>{

    private static final long serialVersionUID = 1L;

    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    
    /**
     * @brief Crea una nuova fascia oraria validata
     * @param oraInizio Orario di inizio della fascia
     * @param oraFine Orario di fine della fascia (successivo a oraInizio)
     * @throws ValidazioneException se uno degli orari è nullo o se oraInizio non precede oraFine
     */
    public FasciaOraria(LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException{
        if (oraInizio == null || oraFine == null) {
            throw new ValidazioneException("Ora di inizio e ora di fine sono obbligatorie.");
        }
        if(!oraInizio.isBefore(oraFine)){
            throw new ValidazioneException("L'ora di inizio deve precedere l'ora di fine.");
        }
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }
    /**
     * @brief Restituisce l'orario di inizio.
     * @return Orario di Inizio
     */
    public LocalTime getOraInizio(){
        return oraInizio;
    }
    /**
     * @brief Restituisce l'orario di fine.
     * @return Orario di Fine
     */
    public LocalTime getOraFine(){
        return oraFine;
    }

    /**
     * @brief Verifica se questa fascia oraria si sovrappone a un'altra.
     * 
     * Due fasce consecutive non sono considerate sovrapposizione
     * @param altra L'altra fascia oraria da confrontare
     * @return true se gli intervalli si sovrappongono, false altrimenti
     */
    public boolean sovrappone(FasciaOraria altra){
        if(altra==null){
            return false;
        }
        return this.oraInizio.isBefore(altra.oraFine) && altra.oraInizio.isBefore(this.oraFine);
    }

    /**
     * @brief Confronta cronologicamente due fasce orarie
     * @param altra La fascia oraria con cui effettuiamo il confronto
     * @return Valore negativo se precede, 0 se uguale, positivo se segue
     */
    @Override 
    public int compareTo(FasciaOraria altra){
        int cmp= this.oraInizio.compareTo(altra.oraInizio);
        if(cmp != 0){
            return cmp;
        }
        return this.oraFine.compareTo(altra.oraFine);
    }
    
    /**
     * @brief Due oggetti sono uguali se hanno lo stesso orario di inizio e di fine.
     * @param o Oggetto da confrontare.
     * @return true se o ha lo stesso orario di inizio e di fine, false altrimenti.
     */
    @Override 
    public boolean equals(Object o){
        if (this == o){
            return true;
        }
        if(!(o instanceof FasciaOraria)){
            return false;
        }
        FasciaOraria that = (FasciaOraria) o;
        return Objects.equals(oraInizio, that.oraInizio) && Objects.equals(oraFine, that.oraFine);
    }
    
    /**
     * @brief Codice hash coerente con equals, calcolato su orario di inizio e di fine.
     * @return Il codice hash.
     */
    @Override 
    public int hashCode() {
        return Objects.hash(oraInizio, oraFine);
    }
    
    /**
     * @brief Rappresentazione testuale per i messaggi e il debug.
     * @return Una descrizione leggibile.
     */
    @Override
    public String toString(){
        return oraInizio + " - " + oraFine;
    }
}
