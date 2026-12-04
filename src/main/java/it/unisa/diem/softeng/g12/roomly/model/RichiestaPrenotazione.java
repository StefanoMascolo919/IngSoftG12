package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @brief Rappresenta una richiesta di prenotazione inviata da un docente all'operatore.
 * Nasce sempre nello stato IN_ATTESA (RF10.b) e puo' transitare in modo irreversibile nello stato
 * APPROVATA o RIUFIUTATA (STM01, RF11).
 * RichiestaPrenotazione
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
     * @param tipoAttivita Tipologia di attivita' (LEZIONE, ESAME, SEMINARIO, ALTRO).
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param dataInizio data della prenotazine (o prima occorrenza se ricorrente).
     * @param fasciaOraria Intervallo orario richiesto.
     * @param dataTermineRicorrenza Data di fine ricorrenza settimanale ( null se richiesta singola).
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
     * @brief Restituisce la tipologia di attivita' richiesta.
     * @return TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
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
     * @return Data di termine, oppure null se la richiesta e' singola.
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
     * @return true se e' ricorrente, false se e' singola.
     */
    public boolean isRicorrente() {
        return dataTermineRicorrenza != null;
    }

    /**
     * @briefVerifica se la richiesta e' scaduta rispetto a un dato istante ad un dato istante temporale (RF11.d)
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
     * @throws IllegalStateException Se la richiesta non si trova piu' nello stato IN_ATTESA e si prova a modificarla nuovamente.
     */
    public void approva(){
        if(stato!= StatoRichiesta.IN_ATTESA){
            throw new IllegalStateException("Impossibile approvare una richiesta nello stato " + stato);
        }
        this.stato = StatoRichiesta.APPROVATA;
    }
    /**
     * @brief Transita la richiesta dello stato IN_ATTESA allo stato RIUFIUTATA.
     * @throws IllegalStateException Se la richiesta non si trova piu' nello stato IN_ATTESA e si prova a modificarla nuovamente.
     */
    public void rifiuta(){
        if(stato != StatoRichiesta.IN_ATTESA){
            throw new IllegalStateException("Impossibile approvare una richiesta nello stato " + stato);
        }
        this.stato = StatoRichiesta.RIFIUTATA;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "[" + stato + "] " + dataInizio + " " + fasciaOraria
                + " | " + aula.getCodiceIdentificativo()
                + " | " + docente.getCognome() + " | " + denominazione;
    }
}
