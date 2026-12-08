package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Contenitore radice serializzabile dell'intero stato applicativo di ROOMLY.
 *
 * Aggrega l'unico account Operatore, le mappe di Docenti e Aule (indicizzate per
 * codice identificativo) e le liste di Prenotazione e RichiestaPrenotazione (RF08).
 */
public class ArchivioDati implements Serializable {

    private static final long serialVersionUID = 1L;

    private Operatore operatore;
    private final Map<String, Docente> docenti;
    private final Map<String, Aula> aule;
    private final List<Prenotazione> prenotazioni;
    private final List<RichiestaPrenotazione> richieste;

    /**
     * @brief Inizializza un archivio vuoto senza operatore registrato.
     */
    public ArchivioDati() {
        this.operatore = null;              //al primo avvio in assoluto non esiste, quindi bisogna creare l'account Operatore con ServizioAutenticazione
        this.docenti = new HashMap<>();     //associa codiceIdentificativo ai docenti
        this.aule = new HashMap<>();        //associa codiceIdentificativo alle aule
        this.prenotazioni = new ArrayList<>();
        this.richieste = new ArrayList<>();
    }

    /**
     * @brief Restituisce l'account Operatore registrato nel sistema.
     * @return Operatore, oppure null se il sistema è al primo avvio.
     */
    public Operatore getOperatore() {
        return operatore;
    }

    /**
     * @brief Imposta l'unico account Operatore del sistema (RF09.d).
     * @param operatore Account Operatore da registrare.
     */
    public void setOperatore(Operatore operatore) {
        this.operatore = operatore;
    }

    /**
     * @brief Restituisce la mappa dei docenti indicizzata per codice identificativo.
     * @return Mappa (codiceIdentificativo -> Docente).
     */
    public Map<String, Docente> getDocenti() {
        return docenti;
    }

    /**
     * @brief Restituisce la mappa delle aule indicizzata per codice identificativo.
     * @return Mappa (codiceIdentificativo -> Aula).
     */
    public Map<String, Aula> getAule() {
        return aule;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni confermate.
     * @return Lista delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Restituisce la lista delle richieste di prenotazione.
     * @return Lista delle richieste.
     */
    public List<RichiestaPrenotazione> getRichieste() {
        return richieste;
    }
}