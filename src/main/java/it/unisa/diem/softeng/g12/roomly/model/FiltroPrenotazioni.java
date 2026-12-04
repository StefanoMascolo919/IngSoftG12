package it.unisa.diem.softeng.g12.roomly.model;

import java.time.LocalDate;

/**
 * @brief Parameter Object immutabile per filtrare l'elenco delle prenotazioni (RF07, RF13).
 * Tutti i criteri sono facoltativi (null o vuoto indica filtro non attivo) e combinabili in AND.
 * FiltroPrenotazioni
 */
public final class FiltroPrenotazioni {
    private final String codiceAula;
    private final String codiceDocente;
    private final LocalDate dataDa;
    private final LocalDate dataA;
    private final TipoAttivita tipoAttivita;

    /**
     * @brief Crea un filtro combinabile per le prenotazioni.
     * @param codiceAula Codice dell'aula da filtrare (null se non filtrato).
     * @param codiceDocente Codice del docente da filtrare (null se non filtrato).
     * @param dataDa Data iniziale inclusa dell'intervallo (null se senza limite inferiore).
     * @param dataA Data finale inclusa dell'intervallo (null se senza limite superiore).
     * @param tipoAttivita Tipo di attivita' da filtrare (null se non filtrato).
     */
    public FiltroPrenotazioni(String codiceAula, String codiceDocente,
        LocalDate dataDa, LocalDate dataA, TipoAttivita tipoAttivita) {
        this.codiceAula = codiceAula;
        this.codiceDocente = codiceDocente;
        this.dataDa = dataDa;
        this.dataA = dataA;
        this.tipoAttivita = tipoAttivita;
    }

    public String getCodiceAula() {
        return codiceAula;
    }

    public String getCodiceDocente() {
        return codiceDocente;
    }

    public LocalDate getDataDa() {
        return dataDa;
    }

    public LocalDate getDataA() {
        return dataA;
    }

    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Valuta se una prenotazione soddisfa tutti i criteri attivi del filtro.
     * @param p La prenotazione da verificare.
     * @return true se la prenotazione rispetta tutti i criteri impostati, falsa altrimenti.
     */
    public boolean soddisfa(Prenotazione p){
        if (p == null) {
            return false; //errore input
        }
        if (codiceAula != null && !codiceAula.isBlank() //filtro aula
             && !codiceAula.equalsIgnoreCase(p.getAula().getCodiceIdentificativo())){
            return false; //verifica se é stato impostato il fitro aula, che la stringa non sia vuota, confronta il codice cercato con quello dell'aula della prenotazione, ignorando quelli diversi
        }
        if (codiceDocente != null && !codiceDocente.isBlank() //filtro docente
        && !codiceDocente.equalsIgnoreCase(p.getDocente().getCodiceIdentificativo())) {
            return false; //verifica se é stato impostato il filtro, che la stringa non sia vuota, confronta codice docente cercato con quello della prenotazione, ignorando quelli diversi
        }
        if (dataDa != null && p.getData().isBefore(dataDa)) { //filtro data iniziale
            return false; //verifica se é stata scelta la data di inizio, se la data é precedente la prenotazione viene scartata
        }
        if (dataA != null && p.getData().isAfter(dataA)) { //filtro data finale
            return false; //verifica se é stata scelta la data di inzizio, se la data é strettamente successiva veiene scartata.
        }
        if (tipoAttivita != null && p.getTipoAttivita() != tipoAttivita) { //filtro per attivitá
            return false; //verifica se l'utente ha selezionato una specifica attivitá, poi confronta i tipi di prenotazioni
        }
        return true; //vengono mostrate le prenotazioni che hanno superato tutti gli if precedenti
    }
    
    /**
     * @brief Valuta se una richiesta soddisfa tutti i criteri attivi del filtro.
     *
     * Il periodo di una richiesta va dalla data di inizio alla data di termine (o alla sola data di inizio
     * se è singola): la richiesta soddisfa il filtro sulle date se questo periodo si sovrappone all'intervallo del filtro.
     * @param r La richiesta da verificare.
     * @return true se la richiesta rispetta tutti i criteri impostati, false altrimenti.
     */
    public boolean soddisfa(RichiestaPrenotazione r) {
        if (r == null) {
            return false;
        }
        if (codiceAula != null && !codiceAula.isBlank()
                && !codiceAula.equalsIgnoreCase(r.getAula().getCodiceIdentificativo())) {
            return false;
        }
        if (codiceDocente != null && !codiceDocente.isBlank()
                && !codiceDocente.equalsIgnoreCase(r.getDocente().getCodiceIdentificativo())) {
            return false;
        }
        LocalDate fine = r.isRicorrente() ? r.getDataTermineRicorrenza() : r.getDataInizio();
        if (dataDa != null && fine.isBefore(dataDa)) {
            return false;
        }
        if (dataA != null && r.getDataInizio().isAfter(dataA)) {
            return false;
        }
        return tipoAttivita == null || r.getTipoAttivita() == tipoAttivita;
    }
}
