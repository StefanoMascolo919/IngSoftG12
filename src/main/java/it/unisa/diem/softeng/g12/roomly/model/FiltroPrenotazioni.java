package it.unisa.diem.softeng.g12.roomly.model;

import java.time.LocalDate;

/**
 * @brief Parameter Object immutabile per filtrare l'elenco delle prenotazioni (RF07, RF13).
 *
 * Tutti i criteri sono facoltativi (null o vuoto indica filtro non attivo) e combinabili in AND.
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
     * @param tipoAttivita Tipo di attività da filtrare (null se non filtrato).
     */
    public FiltroPrenotazioni(String codiceAula, String codiceDocente,
        LocalDate dataDa, LocalDate dataA, TipoAttivita tipoAttivita) {
        this.codiceAula = codiceAula;
        this.codiceDocente = codiceDocente;
        this.dataDa = dataDa;
        this.dataA = dataA;
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce il codice dell'aula cercata.
     * @return Il codice dell'aula cercata, oppure null se il criterio non è impostato.
     */
    public String getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Restituisce il codice del docente cercato.
     * @return Il codice del docente cercato, oppure null se il criterio non è impostato.
     */
    public String getCodiceDocente() {
        return codiceDocente;
    }

    /**
     * @brief Restituisce la data iniziale del periodo.
     * @return La data iniziale del periodo, oppure null se il criterio non è impostato.
     */
    public LocalDate getDataDa() {
        return dataDa;
    }

    /**
     * @brief Restituisce la data finale del periodo.
     * @return La data finale del periodo, oppure null se il criterio non è impostato.
     */
    public LocalDate getDataA() {
        return dataA;
    }

    /**
     * @brief Restituisce il tipo di attività cercato.
     * @return Il tipo di attività cercato, oppure null se il criterio non è impostato.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Valuta se una prenotazione soddisfa tutti i criteri attivi del filtro.
     * @param p La prenotazione da verificare.
     * @return true se la prenotazione rispetta tutti i criteri impostati, false altrimenti.
     */
    public boolean soddisfa(Prenotazione p){
        if (p == null) {
            return false; //errore input
        }
        if (codiceAula != null && !codiceAula.isBlank() //filtro aula
             && !codiceAula.equalsIgnoreCase(p.getAula().getCodiceIdentificativo())){
            return false; //filtro aula impostato e non vuoto: scarta le prenotazioni di un'altra aula
        }
        if (codiceDocente != null && !codiceDocente.isBlank() //filtro docente
        && !codiceDocente.equalsIgnoreCase(p.getDocente().getCodiceIdentificativo())) {
            return false; //filtro docente impostato e non vuoto: scarta le prenotazioni di un altro docente
        }
        if (dataDa != null && p.getData().isBefore(dataDa)) { //filtro data iniziale
            return false; //data iniziale impostata: scarta le prenotazioni precedenti
        }
        if (dataA != null && p.getData().isAfter(dataA)) { //filtro data finale
            return false; //data finale impostata: scarta le prenotazioni successive
        }
        if (tipoAttivita != null && p.getTipoAttivita() != tipoAttivita) { //filtro per attività
            return false; //tipo di attività impostato: scarta le prenotazioni di un altro tipo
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
