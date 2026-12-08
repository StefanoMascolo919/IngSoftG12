package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @brief Rappresenta una singola prenotazione confermata sul calendario di ROOMLY.
 * 
 * Per le prenotazioni ricorrenti settimanali, ogni occorrenza è un'istanza distinta,
 * collegata alle altre tramite lo stesso idSerie (RF05, RF12).
 * Implementa Comparable per l'ordinamento cronologico (RF07.a)
 */
public class Prenotazione implements Serializable, Comparable<Prenotazione> {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String idSerie;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private FasciaOraria fasciaOraria;

    /**
     * @brief Crea una nuova prenotazione confermata.
     * @param id Identificativo univoco immutabile della prenotazione.
     * @param idSerie Identificativo condiviso dalla serie settimanale (null se prenotazione singola).
     * @param aula Aula assegnata alla prenotazione.
     * @param docente Docente responsabile dell'attività.
     * @param tipoAttivita Tipologia dell'attività (LEZIONE, ESAME, SEMINARIO, ALTRO).
     * @param denominazione Nome o descrizione attività.
     * @param data Giorno della prenotazione
     * @param fasciaOraria intervallo orario della prenotazione
     */
    public Prenotazione(String id, String idSerie, Aula aula, Docente docente, TipoAttivita tipoAttivita,
        String denominazione, LocalDate data, FasciaOraria fasciaOraria
    ){
        this.id = id;
        this.idSerie = idSerie;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.data = data;
        this.fasciaOraria = fasciaOraria;
    }

    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * @return ID della prenotazione.
     */
    public String getId(){
        return id;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente di appartenenza.
     * @return ID della serie, oppure null se la prenotazione è singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Indica se questa prenotazione appartiene a una serie ricorrente settimanale.
     * @return true se fa parte di una serie, false se è una prenotazione singola.
     */
    public boolean isRicorrente() {
        return idSerie != null && !idSerie.isBlank();
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return Aula associata.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Aggiorna l'aula prenotata (es. in caso di modifica prenotazione, RF12).
     * @param aula Nuova aula.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Docente associato.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Aggiorna il docente responsabile.
     * @param docente Nuovo docente.
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    /**
     * @brief Restituisce la tipologia di attività.
     * @return TipoAttivita della prenotazione.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Aggiorna la tipologia di attività.
     * @param tipoAttivita Nuovo tipo di attività.
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Denominazione (es. "Ingegneria del Software").
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Aggiorna la denominazione dell'attività.
     * @param denominazione Nuova denominazione.
     */
    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Data dell'occorrenza.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Aggiorna la data della prenotazione.
     * @param data Nuova data.
     */
    public void setData(LocalDate data) {
        this.data = data;
    }

    /**
     * @brief Restituisce la fascia oraria della prenotazione.
     * @return FasciaOraria associata.
     */
    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * @brief Aggiorna la fascia oraria della prenotazione.
     * @param fasciaOraria Nuova fascia oraria.
     */
    public void setFasciaOraria(FasciaOraria fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    /**
     * @brief Verifica se l'inizio della prenotazione è successivo a un dato istante temporale.
     * 
     * Utilizzato nelle cancellazioni a cascata di docenti e aule per eliminare solo le prenotazioni future e preservare lo storico (RF01.c, RF03.c)
     * @param istante Data e ora di riferimento rispetto a cui valutare.
     * @return true se l'inizio della prenotazione è strettamente successivo a istante, false altrimenti.
     */
    public boolean isFuturaRispettoA(LocalDateTime istante){
        if (istante == null || data == null || fasciaOraria == null){
            return false;
        }
        LocalDateTime inizioPrenotazione = LocalDateTime.of(data, fasciaOraria.getOraInizio());
        return  inizioPrenotazione.isAfter(istante);
    }

    /**
     * @brief Confronta cronologicamente due prenotazioni (prima per data, poi per fascia oraria).
     * @param altra La prenotazione con cui effettuare il confronto.
     * @return Valore negativo se precede, 0 se uguale, positivo se segue
     */
    @Override 
    public int compareTo(Prenotazione altra){
        int cmpData = this.data.compareTo(altra.data);
        if (cmpData !=0) {
            return cmpData;
        }
        int cmpFascia = this.fasciaOraria.compareTo(altra.fasciaOraria);
        if(cmpFascia!=0){
            return cmpFascia;
        }
        return this.id.compareTo(altra.id);
    }

    /**
     * @brief Due oggetti sono uguali se hanno lo stesso id.
     * @param o Oggetto da confrontare.
     * @return true se o ha lo stesso id, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione)) {
            return false;
        }
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(id, that.id);
    }

    /**
     * @brief Codice hash coerente con equals, calcolato su id.
     * @return Il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * @brief Rappresentazione testuale per i messaggi e il debug.
     * @return Una descrizione leggibile.
     */
    @Override
    public String toString() {
        return data + " " + fasciaOraria + " | " + aula.getCodiceIdentificativo()
                + " | " + docente.getCognome() + " | " + tipoAttivita + ": " + denominazione;
    }
}

