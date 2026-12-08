package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @brief Rappresenta una richiesta di prenotazione inviata da un docente all'operatore.
 *
 * Nasce sempre nello stato IN_ATTESA (RF10.b) e può transitare in modo irreversibile nello stato
 * APPROVATA o RIFIUTATA (STM01, RF11).
 */
public class RichiestaPrenotazione implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipoAttivita;
    private final String denominazione;
    private final LocalDate dataInizio;
    private final FasciaOraria fasciaOraria;
    private final LocalDate dataTermineRicorrenza;
    private StatoRichiesta stato;

    /**
     * @brief Crea una nuova richiesta di prenotazione nello stato iniziale IN_ATTESA.
     * @param id Identificativo univoco della richiesta.
     * @param aula Aula richiesta.
     * @param docente Docente che invia la richiesta.
     * @param tipoAttivita Tipologia di attività (LEZIONE, ESAME, SEMINARIO, ALTRO).
     * @param denominazione Nome o descrizione dell'attività.
     * @param dataInizio Data della prenotazione (o prima occorrenza se ricorrente).
     * @param fasciaOraria Intervallo orario richiesto.
     * @param dataTermineRicorrenza Data di fine ricorrenza settimanale (null se richiesta singola).
     */
    public RichiestaPrenotazione(String id, Aula aula, Docente docente, TipoAttivita tipoAttivita,
        String denominazione, LocalDate dataInizio, FasciaOraria fasciaOraria, LocalDate dataTermineRicorrenza){
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.dataInizio = dataInizio;
        this.fasciaOraria = fasciaOraria;
        this.dataTermineRicorrenza = dataTermineRicorrenza;
        this.stato = StatoRichiesta.IN_ATTESA;
    }
    
    /**
     * @brief Restituisce l'identificativo univoco della richiesta.
     * @return ID della richiesta.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce l'aula richiesta.
     * @return Aula associata.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente che ha inviato la richiesta.
     * @return Docente richiedente.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la tipologia di attività richiesta.
     * @return TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Denominazione.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce la data della richiesta (o prima data se ricorrente).
     * @return Data di inizio.
     */
    public LocalDate getDataInizio() {
        return dataInizio;
    }

    /**
     * @brief Restituisce la fascia oraria richiesta.
     * @return FasciaOraria.
     */
    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza settimanale.
     * @return Data di termine, oppure null se la richiesta è singola.
     */
    public LocalDate getDataTermineRicorrenza() {
        return dataTermineRicorrenza;
    }

    /**
     * @brief Restituisce lo stato corrente della richiesta.
     * @return IN_ATTESA, APPROVATA oppure RIFIUTATA.
     */
    public StatoRichiesta getStato() {
        return stato;
    }

    /**
     * @brief Indica se la richiesta riguarda una serie settimanale ricorrente.
     * @return true se è ricorrente, false se è singola.
     */
    public boolean isRicorrente() {
        return dataTermineRicorrenza != null;
    }

    /**
     * @brief Verifica se la richiesta è scaduta rispetto a un dato istante (RF11.d).
     * @param istante Data e ora corrente rispetto a cui valutare la scadenza.
     * @return true se la data e ora di inizio della richiesta sono già passate, altrimenti false.
     */
    public boolean isScadutaRispettoA(LocalDateTime istante){
        if (istante == null || dataInizio == null || fasciaOraria == null){
            return false;
        }
        LocalDateTime inizio = LocalDateTime.of(dataInizio, fasciaOraria.getOraInizio());
        return inizio.isBefore(istante);
    }

    /**
     * @brief Transita la richiesta dallo stato IN_ATTESA allo stato APPROVATA.
     * @throws IllegalStateException Se la richiesta non si trova più nello stato IN_ATTESA e si prova a modificarla nuovamente.
     */
    public void approva(){
        if(stato!= StatoRichiesta.IN_ATTESA){
            throw new IllegalStateException("Impossibile approvare una richiesta nello stato " + stato);
        }
        this.stato = StatoRichiesta.APPROVATA;
    }
    /**
     * @brief Transita la richiesta dallo stato IN_ATTESA allo stato RIFIUTATA.
     * @throws IllegalStateException Se la richiesta non si trova più nello stato IN_ATTESA e si prova a modificarla nuovamente.
     */
    public void rifiuta(){
        if(stato != StatoRichiesta.IN_ATTESA){
            throw new IllegalStateException("Impossibile rifiutare una richiesta nello stato " + stato);
        }
        this.stato = StatoRichiesta.RIFIUTATA;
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
        if (!(o instanceof RichiestaPrenotazione)) {
            return false;
        }
        RichiestaPrenotazione that = (RichiestaPrenotazione) o;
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
        return "[" + stato + "] " + dataInizio + " " + fasciaOraria
                + " | " + aula.getCodiceIdentificativo()
                + " | " + docente.getCognome() + " | " + denominazione;
    }
}
