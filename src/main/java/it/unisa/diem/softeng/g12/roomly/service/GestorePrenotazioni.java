package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @brief Gestisce ciclo di vita, filtraggio, ricerca aule libere e cascate delle prenotazioni (RF04.c, RF05, RF07, RF12, RF13).
 */
public class GestorePrenotazioni {

    private final ArchivioDati archivio;
    private final VerificatoreSovrapposizioni verificatore;

    /**
     * @brief Inizializza il gestore delle prenotazioni.
     * @param archivio Archivio dati condiviso del sistema.
     * @param verificatore Componente centralizzato per il controllo dei conflitti (RF06).
     */
    public GestorePrenotazioni(ArchivioDati archivio, VerificatoreSovrapposizioni verificatore) {
        this.archivio = archivio;
        this.verificatore = verificatore;
    }

    /**
     * @brief Inserisce una prenotazione singola previa validazione e verifica sovrapposizioni (RF05.a, RF06).
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile.
     * @param tipoAttivita Tipologia dell'attivita'.
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param data Data della prenotazione (non passata).
     * @param fascia Fascia oraria richiesta.
     * @param oggi Data corrente di riferimento.
     * @return La Prenotazione confermata e aggiunta in archivio.
     * @throws ValidazioneException Se i campi sono invalidi o la data e' nel passato.
     * @throws ConflittoPrenotazioneException Se l'aula non e' disponibile o esistono conflitti su aula/docente.
     */
    public Prenotazione inserisciSingola(
            Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
            LocalDate data, FasciaOraria fascia, LocalDate oggi)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce atomicamente una serie settimanale ricorrente (RF05.b, RF06).
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile.
     * @param tipoAttivita Tipologia dell'attivita'.
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param dataInizio Data della prima occorrenza (non passata).
     * @param dataTermine Data di fine ricorrenza compresa.
     * @param fascia Fascia oraria richiesta.
     * @param oggi Data corrente di riferimento.
     * @return Lista delle prenotazioni confermate appartenenti alla stessa serie.
     * @throws ValidazioneException Se i parametri o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una data della serie presenta conflitti.
     */
    public List<Prenotazione> inserisciRicorrente(
            Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermine, FasciaOraria fascia, LocalDate oggi)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica una prenotazione singola oppure una prenotazione e le successive della stessa serie (RF12).
     * @param idPrenotazione ID della prenotazione di partenza.
     * @param nuovaAula Nuova aula assegnata.
     * @param nuovoDocente Nuovo docente responsabile.
     * @param nuovoTipo Nuova tipologia di attivita'.
     * @param nuovaDenominazione Nuova denominazione.
     * @param nuovaData Nuova data (per la serie, sposta le occorrenze mantenendo la cadenza settimanale).
     * @param nuovaFascia Nuova fascia oraria.
     * @param includiSuccessive true per applicare la modifica anche alle occorrenze successive della serie.
     * @param oggi Data corrente di riferimento.
     * @return Lista delle prenotazioni aggiornate.
     * @throws ValidazioneException Se la prenotazione non esiste o i nuovi dati non sono validi.
     * @throws ConflittoPrenotazioneException Se la modifica genera conflitti su una o piu' date.
     */
    public List<Prenotazione> modifica(
            String idPrenotazione, Aula nuovaAula, Docente nuovoDocente, TipoAttivita nuovoTipo,
            String nuovaDenominazione, LocalDate nuovaData, FasciaOraria nuovaFascia,
            boolean includiSuccessive, LocalDate oggi)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella una singola prenotazione oppure la prenotazione e le successive della serie (RF05.c, RF05.d).
     * @param idPrenotazione ID della prenotazione da cancellare.
     * @param includiSuccessive true per rimuovere anche tutte le occorrenze successive con lo stesso idSerie.
     * @return Numero di prenotazioni effettivamente rimosse.
     * @throws ValidazioneException Se la prenotazione non e' presente in archivio.
     */
    public int cancella(String idPrenotazione, boolean includiSuccessive) throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate cronologicamente (RF07.a).
     * @return Lista ordinata di prenotazioni.
     */
    public List<Prenotazione> elencaTutte() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtra le prenotazioni secondo i criteri combinati e le ordina cronologicamente (RF07, RF13).
     * @param filtro Criteri di filtraggio (null restituisce tutte le prenotazioni).
     * @return Lista ordinata delle prenotazioni che soddisfano il filtro.
     */
    public List<Prenotazione> cerca(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Trova le aule disponibili e libere in una specifica data e fascia oraria (RF04.c).
     * @param data Giorno richiesto.
     * @param fascia Fascia oraria richiesta.
     * @param capienzaMinima Capienza minima richiesta (null se non filtrata).
     * @param oggi Data corrente per verificare stati di ripristino aule.
     * @return Lista delle aule libere che soddisfano i criteri.
     * @throws ValidazioneException Se data o fascia sono nulle.
     */
    public List<Aula> cercaAuleLibere(LocalDate data, FasciaOraria fascia, Integer capienzaMinima, LocalDate oggi)
            throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni future associate a un docente (per conferma pre-cancellazione, RF01.c).
     * @param codiceDocente Codice identificativo del docente.
     * @param istante Istante temporale di riferimento.
     * @return Numero di prenotazioni future coinvolte.
     */
    public int contaFuturePerDocente(String codiceDocente, LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove le sole prenotazioni future associate a un docente preservando lo storico passato (RF01.c).
     * @param codiceDocente Codice identificativo del docente.
     * @param istante Istante temporale di riferimento.
     * @return Numero di prenotazioni rimosse.
     */
    public int rimuoviFuturePerDocente(String codiceDocente, LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni future associate a un'aula (per conferma pre-cancellazione, RF03.c).
     * @param codiceAula Codice identificativo dell'aula.
     * @param istante Istante temporale di riferimento.
     * @return Numero di prenotazioni future coinvolte.
     */
    public int contaFuturePerAula(String codiceAula, LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove le sole prenotazioni future associate a un'aula preservando lo storico passato (RF03.c).
     * @param codiceAula Codice identificativo dell'aula.
     * @param istante Istante temporale di riferimento.
     * @return Numero di prenotazioni rimosse.
     */
    public int rimuoviFuturePerAula(String codiceAula, LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni future che ricadono in un periodo di indisponibilita' dell'aula (RF14).
     * @param codiceAula Codice identificativo dell'aula.
     * @param dataRipristino Data di ripristino prevista (null se a tempo indeterminato).
     * @param istante Istante temporale di riferimento.
     * @return Numero di prenotazioni future coinvolte.
     */
    public int contaCoinvolteDaIndisponibilita(String codiceAula, LocalDate dataRipristino, LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove le prenotazioni future che ricadono nel periodo di indisponibilita' dell'aula (RF14).
     * @param codiceAula Codice identificativo dell'aula.
     * @param dataRipristino Data di ripristino prevista (null se a tempo indeterminato).
     * @param istante Istante temporale di riferimento.
     * @return Numero di prenotazioni rimosse.
     */
    public int rimuoviCoinvolteDaIndisponibilita(String codiceAula, LocalDate dataRipristino, LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }
}