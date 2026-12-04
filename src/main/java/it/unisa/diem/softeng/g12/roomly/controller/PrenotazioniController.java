package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Controller per gestione prenotazoni, filtri, ricerca aule libere ed esportazione CSV (RF04.c, RF05, RF07, RF12, RF13, RF15).
 * PrenotazioneController
 */
public class PrenotazioniController {
    private final SistemaRoomly sistema;

    /**
     * @brief Inizializza il controller iniettando il Facade di sistema.
     * @param sistema Istanza centrale di SistemaRoomly.
     */
    public PrenotazioniController(SistemaRoomly sistema){
        this.sistema=sistema;
    }

    /**
     * @brief Gestisce l'inserimento di una prenotazione singola (RF05.a).
     * @param codiceAula Codice dell'aula.
     * @param codiceDocente Codice del docente.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Denominazione dell'attivita'.
     * @param data Data della prenotazione.
     * @param fascia Fascia oraria.
     * @return La Prenotazione confermata.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se i dati non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti o aula non disponibile.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public Prenotazione onInserisciSingola(
            String codiceAula, String codiceDocente, TipoAttivita tipoAttivita,
            String denominazione, LocalDate data, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce l'inserimento atomico di una prenotazione ricorrente settimanale (RF05.b, RF06).
     * @param codiceAula Codice dell'aula.
     * @param codiceDocente Codice del docente.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Denominazione dell'attivita'.
     * @param dataInizio Prima data della serie.
     * @param dataTermine Data finale inclusa della serie.
     * @param fascia Fascia oraria.
     * @return Lista delle prenotazioni create.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una data presenta conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> onInserisciRicorrente(
            String codiceAula, String codiceDocente, TipoAttivita tipoAttivita,
            String denominazione, LocalDate dataInizio, LocalDate dataTermine, FasciaOraria fascia)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce la modifica di una prenotazione singola o di una serie futura (RF12).
     * @param idPrenotazione ID della prenotazione.
     * @param nuovoCodiceAula Nuovo codice aula.
     * @param nuovoCodiceDocente Nuovo codice docente.
     * @param nuovoTipo Nuova tipologia di attivita'.
     * @param nuovaDenominazione Nuova denominazione.
     * @param nuovaData Nuova data.
     * @param nuovaFascia Nuova fascia oraria.
     * @param includiSuccessive true per applicare la modifica anche alle occorrenze successive.
     * @return Lista delle prenotazioni aggiornate.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se la prenotazione o i nuovi dati non sono validi.
     * @throws ConflittoPrenotazioneException Se la modifica genera conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public List<Prenotazione> onModificaPrenotazione(
            String idPrenotazione, String nuovoCodiceAula, String nuovoCodiceDocente,
            TipoAttivita nuovoTipo, String nuovaDenominazione, LocalDate nuovaData,
            FasciaOraria nuovaFascia, boolean includiSuccessive)
            throws AutorizzazioneException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce la cancellazione di una prenotazione singola o delle occorrenze future della serie (RF05.c-d).
     * @param idPrenotazione ID della prenotazione.
     * @param includiSuccessive true per cancellare anche le occorrenze successive.
     * @return Numero di prenotazioni cancellate.
     * @throws AutorizzazioneException Se l'utente corrente non e' Operatore.
     * @throws ValidazioneException Se la prenotazione non esiste.
     * @throws PersistenzaException Se il salvataggio fallisce.
     */
    public int onCancellaPrenotazione(String idPrenotazione, boolean includiSuccessive)
            throws AutorizzazioneException, ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni filtrate in ordine cronologico (RF07, RF13).
     * @param filtro Criteri combinabili (null per l'elenco completo).
     * @return Lista ordinata delle prenotazioni.
     */
    public List<Prenotazione> onFiltraPrenotazioni(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule disponibili e libere in una specifica data e fascia oraria (RF04.c).
     * @param data Giorno richiesto.
     * @param fascia Fascia oraria richiesta.
     * @param capienzaMinima Capienza minima richiesta (null se non filtrata).
     * @return Lista delle aule libere.
     * @throws ValidazioneException Se data o fascia sono nulle.
     */
    public List<Aula> onCercaAuleLibere(LocalDate data, FasciaOraria fascia, Integer capienzaMinima)
            throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Esporta l'elenco completo delle prenotazioni nel file CSV scelto dall'utente (RF15).
     * @param destinazione Percorso del file CSV di destinazione.
     * @throws PersistenzaException Se la scrittura del file fallisce.
     */
    public void onEsportaCSV(Path destinazione) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
