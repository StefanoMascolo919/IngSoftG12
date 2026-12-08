package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.StatoRichiesta;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * @brief Gestisce il workflow delle richieste di prenotazione dei docenti (RF10, RF11, RF14).
 */
public class GestoreRichieste {

    private final ArchivioDati archivio;
    private final VerificatoreSovrapposizioni verificatore;
    private final GestorePrenotazioni gestorePrenotazioni;

    /**
     * @brief Inizializza il gestore delle richieste di prenotazione.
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
     */
    public RichiestaPrenotazione inviaRichiesta(
            Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
            LocalDate dataInizio, LocalDate dataTermineRicorrenza, FasciaOraria fascia, LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {

        if (aula == null) {
            throw new ValidazioneException("L'aula richiesta e' obbligatoria.");
        }
        if (docente == null) {
            throw new ValidazioneException("Il docente richiedente e' obbligatorio.");
        }
        if (tipoAttivita == null) {
            throw new ValidazioneException("Il tipo di attivita' e' obbligatorio.");
        }
        if (denominazione == null || denominazione.isBlank()) {
            throw new ValidazioneException("La denominazione dell'attivita' e' obbligatoria.");
        }
        if (dataInizio == null) {
            throw new ValidazioneException("La data di inizio e' obbligatoria.");
        }
        if (fascia == null) {
            throw new ValidazioneException("La fascia oraria e' obbligatoria.");
        }
        if (adesso == null) {
            throw new ValidazioneException("L'istante corrente e' obbligatorio.");
        }
        if (LocalDateTime.of(dataInizio, fascia.getOraInizio()).isBefore(adesso)) {
            throw new ValidazioneException("Non e' possibile inviare una richiesta per una data/ora gia' passata.");
        }

        List<LocalDate> dateDaVerificare;
        if (dataTermineRicorrenza != null) {
            dateDaVerificare = verificatore.generaDateRicorrenza(dataInizio, dataTermineRicorrenza);
        } else {
            dateDaVerificare = List.of(dataInizio);
        }

        List<ConflittoPrenotazione> conflitti = verificatore.verifica(
                aula, docente, dateDaVerificare, fascia, Collections.emptySet(), archivio.getPrenotazioni());
        if (!conflitti.isEmpty()) {
            throw new ConflittoPrenotazioneException("Impossibile inviare la richiesta: conflitti rilevati.", conflitti);
        }

        RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                UUID.randomUUID().toString(),
                aula,
                docente,
                tipoAttivita,
                denominazione.trim(),
                dataInizio,
                fascia,
                dataTermineRicorrenza);

        archivio.getRichieste().add(richiesta);
        return richiesta;
    }

    /**
     * @brief Approva una richiesta in attesa creando le relative prenotazioni confermate (RF11.b).
     */
    public List<Prenotazione> approva(String idRichiesta, LocalDateTime istanteCorrente)
            throws ValidazioneException, ConflittoPrenotazioneException {

        if (istanteCorrente == null) {
            throw new ValidazioneException("L'istante corrente e' obbligatorio.");
        }
        RichiestaPrenotazione richiesta = trovaPerId(idRichiesta);

        if (richiesta.getStato() != StatoRichiesta.IN_ATTESA) {
            throw new ValidazioneException("La richiesta non e' nello stato IN_ATTESA.");
        }
        if (richiesta.isScadutaRispettoA(istanteCorrente)) {
            richiesta.rifiuta();
            throw new ValidazioneException("La richiesta e' scaduta ed e' stata rifiutata automaticamente.");
        }

        List<Prenotazione> create;
        if (richiesta.isRicorrente()) {
            create = gestorePrenotazioni.inserisciRicorrente(
                    richiesta.getAula(),
                    richiesta.getDocente(),
                    richiesta.getTipoAttivita(),
                    richiesta.getDenominazione(),
                    richiesta.getDataInizio(),
                    richiesta.getDataTermineRicorrenza(),
                    richiesta.getFasciaOraria(),
                    istanteCorrente);
        } else {
            Prenotazione p = gestorePrenotazioni.inserisciSingola(
                    richiesta.getAula(),
                    richiesta.getDocente(),
                    richiesta.getTipoAttivita(),
                    richiesta.getDenominazione(),
                    richiesta.getDataInizio(),
                    richiesta.getFasciaOraria(),
                    istanteCorrente);
            create = List.of(p);
        }

        richiesta.approva();
        return create;
    }

    /**
     * @brief Rifiuta manualmente una richiesta in stato IN_ATTESA (RF11.c).
     */
    public void rifiuta(String idRichiesta) throws ValidazioneException {
        RichiestaPrenotazione richiesta = trovaPerId(idRichiesta);
        if (richiesta.getStato() != StatoRichiesta.IN_ATTESA) {
            throw new ValidazioneException("La richiesta non e' piu' in attesa.");
        }
        richiesta.rifiuta();
    }

    /**
     * @brief Rifiuta automaticamente tutte le richieste IN_ATTESA la cui data di inizio e' gia' passata (RF11.d).
     */
    public int rifiutaScadute(LocalDateTime istanteCorrente) {
        if (istanteCorrente == null) {
            return 0;
        }
        int conteggio = 0;
        for (RichiestaPrenotazione r : archivio.getRichieste()) {
            if (r.getStato() == StatoRichiesta.IN_ATTESA && r.isScadutaRispettoA(istanteCorrente)) {
                r.rifiuta();
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * @brief Restituisce tutte le richieste attualmente nello stato IN_ATTESA (RF11).
     */
    public List<RichiestaPrenotazione> elencaInAttesa() {
        List<RichiestaPrenotazione> risultato = new ArrayList<>();
        for (RichiestaPrenotazione r : archivio.getRichieste()) {
            if (r.getStato() == StatoRichiesta.IN_ATTESA) {
                risultato.add(r);
            }
        }
        return risultato;
    }

    /**
     * @brief Restituisce tutte le richieste inviate da uno specifico docente (RF10).
     */
    public List<RichiestaPrenotazione> elencaPerDocente(String codiceDocente) {
        if (codiceDocente == null || codiceDocente.isBlank()) {
            return Collections.emptyList();
        }
        List<RichiestaPrenotazione> risultato = new ArrayList<>();
        for (RichiestaPrenotazione r : archivio.getRichieste()) {
            if (r.getDocente() != null && codiceDocente.equals(r.getDocente().getCodiceIdentificativo())) {
                risultato.add(r);
            }
        }
        return risultato;
    }

    /**
     * @brief Restituisce le richieste «In attesa» che soddisfano un filtro (cascate di RF01.c, RF03.c, RF14.a).
     */
    public List<RichiestaPrenotazione> cercaInAttesa(FiltroPrenotazioni filtro) {
        List<RichiestaPrenotazione> risultato = new ArrayList<>();
        for (RichiestaPrenotazione r : archivio.getRichieste()) {
            if (r.getStato() == StatoRichiesta.IN_ATTESA && corrispondeAlFiltro(r, filtro)) {
                risultato.add(r);
            }
        }
        return risultato;
    }

    /**
     * @brief Rifiuta le richieste «In attesa» che soddisfano un filtro (cascate di RF01.c, RF03.c, RF14.a).
     */
    public void rifiutaInAttesa(FiltroPrenotazioni filtro) {
        for (RichiestaPrenotazione r : archivio.getRichieste()) {
            if (r.getStato() == StatoRichiesta.IN_ATTESA && corrispondeAlFiltro(r, filtro)) {
                r.rifiuta();
            }
        }
    }

    private RichiestaPrenotazione trovaPerId(String id) throws ValidazioneException {
        if (id == null || id.isBlank()) {
            throw new ValidazioneException("L'identificativo della richiesta e' obbligatorio.");
        }
        for (RichiestaPrenotazione r : archivio.getRichieste()) {
            if (id.equals(r.getId())) {
                return r;
            }
        }
        throw new ValidazioneException("Nessuna richiesta trovata con id: " + id);
    }

    private boolean corrispondeAlFiltro(RichiestaPrenotazione r, FiltroPrenotazioni filtro) {
        if (filtro == null) {
            return true;
        }
        List<LocalDate> date;
        if (r.isRicorrente()) {
            try {
                date = verificatore.generaDateRicorrenza(r.getDataInizio(), r.getDataTermineRicorrenza());
            } catch (ValidazioneException e) {
                date = List.of(r.getDataInizio());
            }
        } else {
            date = List.of(r.getDataInizio());
        }

        for (LocalDate d : date) {
            Prenotazione fittizia = new Prenotazione(
                    r.getId(),
                    null,
                    r.getAula(),
                    r.getDocente(),
                    r.getTipoAttivita(),
                    r.getDenominazione(),
                    d,
                    r.getFasciaOraria());
            if (filtro.soddisfa(fittizia)) {
                return true;
            }
        }
        return false;
    }
}