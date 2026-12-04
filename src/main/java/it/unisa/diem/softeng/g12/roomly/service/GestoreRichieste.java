package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @brief Gestisce il workflow delle richieste di prenotazione dei docenti (RF10, RF11, RF14).
 */
public class GestoreRichieste {

    private final ArchivioDati archivio;
    private final VerificatoreSovrapposizioni verificatore;
    private final GestorePrenotazioni gestorePrenotazioni;

    /**
     * @brief Inizializza il gestore delle richieste di prenotazione.
     * @param archivio Archivio dati condiviso del sistema.
     * @param verificatore Componente per la verifica preventiva di disponibilita' e conflitti.
     * @param gestorePrenotazioni Gestore delegato alla creazione delle prenotazioni in fase di approvazione.
     */
    public GestoreRichieste(
            ArchivioDati archivio,
            VerificatoreSovrapposizioni verificatore,
            GestorePrenotazioni gestorePrenotazioni) {
        this.archivio = archivio;
        this.verificatore = verificatore;
        this.gestorePrenotazioni = gestorePrenotazioni;
    }

    /**
     * @brief Invia una nuova richiesta di prenotazione in stato IN_ATTESA previa verifica conflitti (RF10).
     * @param aula Aula richiesta.
     * @param docente Docente richiedente.
     * @param tipoAttivita Tipologia di attivita'.
     * @param denominazione Nome o descrizione dell'attivita'.
     * @param dataInizio Data della prenotazione o prima occorrenza.
     * @param dataTermineRicorrenza Data di fine ricorrenza (null se singola).
     * @param fascia Fascia oraria richiesta.
     * @param adesso Data e ora correnti: data e ora di inizio non possono essere già passate (RF05.x.3).
     * @return La RichiestaPrenotazione registrata.
     * @throws ValidazioneException Se i dati o le date non sono validi.
     * @throws ConflittoPrenotazioneException Se esistono conflitti su aula/docente o aula non disponibile.
     */
    public RichiestaPrenotazione inviaRichiesta(
            Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermineRicorrenza, FasciaOraria fascia, LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Approva una richiesta in attesa creando le relative prenotazioni confermate (RF11.a).
     * @param idRichiesta ID della richiesta da approvare.
     * @param istanteCorrente Data e ora corrente per rilevare richieste scadute.
     * @return Lista delle prenotazioni create a seguito dell'approvazione.
     * @throws ValidazioneException Se la richiesta non esiste, non e' IN_ATTESA o e' scaduta.
     * @throws ConflittoPrenotazioneException Se nel frattempo e' insorto un conflitto su una o piu' date.
     */
    public List<Prenotazione> approva(String idRichiesta, LocalDateTime istanteCorrente)
            throws ValidazioneException, ConflittoPrenotazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rifiuta manualmente una richiesta in stato IN_ATTESA (RF11.b).
     * @param idRichiesta ID della richiesta da rifiutare.
     * @throws ValidazioneException Se la richiesta non esiste o non e' piu' in attesa.
     */
    public void rifiuta(String idRichiesta) throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rifiuta automaticamente tutte le richieste IN_ATTESA la cui data di inizio e' gia' passata (RF11.d).
     * @param istanteCorrente Data e ora corrente di riferimento.
     * @return Numero di richieste scadute passate allo stato RIFIUTATA.
     */
    public int rifiutaScadute(LocalDateTime istanteCorrente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le richieste attualmente nello stato IN_ATTESA (RF11).
     * @return Lista delle richieste in attesa.
     */
    public List<RichiestaPrenotazione> elencaInAttesa() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le richieste inviate da uno specifico docente (RF10).
     * @param codiceDocente Codice identificativo del docente.
     * @return Lista delle richieste del docente.
     */
    public List<RichiestaPrenotazione> elencaPerDocente(String codiceDocente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le richieste «In attesa» che soddisfano un filtro (cascate di RF01.c, RF03.c, RF14.a).
     * @param filtro Criteri di selezione: il docente, l'aula oppure l'aula e il periodo di indisponibilità.
     * @return Le richieste in attesa coinvolte.
     */
    public List<RichiestaPrenotazione> cercaInAttesa(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rifiuta le richieste «In attesa» che soddisfano un filtro (cascate di RF01.c, RF03.c, RF14.a).
     * @param filtro Criteri di selezione, come in cercaInAttesa.
     */
    public void rifiutaInAttesa(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }
}