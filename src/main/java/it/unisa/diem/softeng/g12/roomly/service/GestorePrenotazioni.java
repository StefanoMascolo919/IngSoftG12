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
     * @param adesso Data e ora correnti: data e ora di inizio non possono essere già passate (RF05.x.3).
     * @return La Prenotazione confermata e aggiunta in archivio.
     * @throws ValidazioneException Se i campi sono invalidi o la data e' nel passato.
     * @throws ConflittoPrenotazioneException Se l'aula non e' disponibile o esistono conflitti su aula/docente.
     */
    public Prenotazione inserisciSingola(
            Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
            LocalDate data, FasciaOraria fascia, LocalDateTime adesso)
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
     * @param adesso Data e ora correnti: data e ora di inizio non possono essere già passate (RF05.x.3).
     * @return Lista delle prenotazioni confermate appartenenti alla stessa serie.
     * @throws ValidazioneException Se i parametri o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una data della serie presenta conflitti.
     */
    public List<Prenotazione> inserisciRicorrente(
            Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermine, FasciaOraria fascia, LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica una sola occorrenza, anche se fa parte di una serie (RF12).
     * @param idPrenotazione ID della prenotazione da modificare.
     * @param nuovaAula Nuova aula assegnata.
     * @param nuovoDocente Nuovo docente responsabile.
     * @param nuovoTipo Nuova tipologia di attività.
     * @param nuovaDenominazione Nuova denominazione.
     * @param nuovaData Nuova data.
     * @param nuovaFascia Nuova fascia oraria.
     * @param adesso Data e ora correnti: la nuova data e ora di inizio non possono essere passate.
     * @return La prenotazione modificata.
     * @throws ValidazioneException Se la prenotazione non esiste o i nuovi dati non sono validi.
     * @throws ConflittoPrenotazioneException Se la modifica crea un conflitto (RF06).
     */
    public Prenotazione modificaOccorrenza(
            String idPrenotazione, Aula nuovaAula, Docente nuovoDocente, TipoAttivita nuovoTipo,
            String nuovaDenominazione, LocalDate nuovaData, FasciaOraria nuovaFascia, LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica tutte le occorrenze future della serie a cui appartiene la prenotazione (RF12).
     *
     * Le date delle occorrenze restano invariate; cambiano aula, docente, attività e fascia oraria.
     * @param idPrenotazione ID di un'occorrenza della serie.
     * @param nuovaAula Nuova aula assegnata.
     * @param nuovoDocente Nuovo docente responsabile.
     * @param nuovoTipo Nuova tipologia di attività.
     * @param nuovaDenominazione Nuova denominazione.
     * @param nuovaFascia Nuova fascia oraria.
     * @param adesso Data e ora correnti: le occorrenze già passate non vengono modificate.
     * @return Le occorrenze modificate.
     * @throws ValidazioneException Se la prenotazione non esiste o non fa parte di una serie.
     * @throws ConflittoPrenotazioneException Se almeno un'occorrenza sarebbe in conflitto.
     */
    public List<Prenotazione> modificaSerieFutura(
            String idPrenotazione, Aula nuovaAula, Docente nuovoDocente, TipoAttivita nuovoTipo,
            String nuovaDenominazione, FasciaOraria nuovaFascia, LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella una sola prenotazione, anche se fa parte di una serie (RF05.c).
     * @param idPrenotazione ID della prenotazione da cancellare.
     * @throws ValidazioneException Se la prenotazione non è presente in archivio.
     */
    public void cancellaOccorrenza(String idPrenotazione) throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella tutte le occorrenze future della serie a cui appartiene la prenotazione (RF05.d).
     * @param idPrenotazione ID di un'occorrenza della serie.
     * @param adesso Data e ora correnti: le occorrenze già passate restano nello storico.
     * @throws ValidazioneException Se la prenotazione non esiste o non fa parte di una serie.
     */
    public void cancellaSerieFutura(String idPrenotazione, LocalDateTime adesso) throws ValidazioneException {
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
     * @brief Restituisce le prenotazioni future che soddisfano un filtro (cascate di RF01.c, RF03.c, RF14.a).
     * @param filtro Criteri di selezione: il docente, l'aula oppure l'aula e il periodo di indisponibilità.
     * @param adesso Data e ora correnti: le prenotazioni già iniziate restano nello storico.
     * @return Le prenotazioni future coinvolte, in ordine cronologico.
     */
    public List<Prenotazione> cercaFuture(FiltroPrenotazioni filtro, LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella le prenotazioni future che soddisfano un filtro (cascate di RF01.c, RF03.c, RF14.a).
     * @param filtro Criteri di selezione, come in cercaFuture.
     * @param adesso Data e ora correnti: le prenotazioni già iniziate restano nello storico.
     */
    public void cancellaFuture(FiltroPrenotazioni filtro, LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }
}