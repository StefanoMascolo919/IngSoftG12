package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @brief Gestisce creazione, modifica, cancellazione e ricerca delle prenotazioni confermate (RF04, RF05, RF06, RF12, RF13).
 */
public class GestorePrenotazioni {

    private final ArchivioDati archivio;
    private final VerificatoreSovrapposizioni verificatore;

    /**
     * @brief Inizializza il gestore delle prenotazioni.
     * @param archivio Archivio dati condiviso del sistema.
     * @param verificatore Componente per la verifica delle sovrapposizioni temporali.
     */
    public GestorePrenotazioni(ArchivioDati archivio, VerificatoreSovrapposizioni verificatore) {
        this.archivio = archivio;
        this.verificatore = verificatore;
    }

    /**
     * @brief Inserisce una prenotazione singola verificando validita' dei campi e assenza di conflitti (RF05.a, RF06).
     */
    public Prenotazione inserisciSingola(
            Aula aula,
            Docente docente,
            TipoAttivita tipoAttivita,
            String denominazione,
            LocalDate data,
            FasciaOraria fasciaOraria,
            LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {

        validaParametriComuni(aula, docente, tipoAttivita, denominazione, fasciaOraria, adesso);
        if (data == null) {
            throw new ValidazioneException("La data della prenotazione e' obbligatoria.");
        }
        if (LocalDateTime.of(data, fasciaOraria.getOraInizio()).isBefore(adesso)) {
            throw new ValidazioneException("Non e' possibile inserire una prenotazione nel passato.");
        }

        List<ConflittoPrenotazione> conflitti = verificatore.verifica(
                aula, docente, List.of(data), fasciaOraria, Collections.emptySet(), archivio.getPrenotazioni());
        if (!conflitti.isEmpty()) {
            throw new ConflittoPrenotazioneException("Conflitto rilevato nella prenotazione.", conflitti);
        }

        Prenotazione nuova = new Prenotazione(
                UUID.randomUUID().toString(),
                null,
                aula,
                docente,
                tipoAttivita,
                denominazione.trim(),
                data,
                fasciaOraria);

        archivio.getPrenotazioni().add(nuova);
        return nuova;
    }

    /**
     * @brief Inserisce atomicamente una serie ricorrente settimanale (RF05.b, RF06, RNF03).
     */
    public List<Prenotazione> inserisciRicorrente(
            Aula aula,
            Docente docente,
            TipoAttivita tipoAttivita,
            String denominazione,
            LocalDate dataInizio,
            LocalDate dataTermineRicorrenza,
            FasciaOraria fasciaOraria,
            LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {

        validaParametriComuni(aula, docente, tipoAttivita, denominazione, fasciaOraria, adesso);
        if (dataInizio == null || dataTermineRicorrenza == null) {
            throw new ValidazioneException("Le date di inizio e termine ricorrenza sono obbligatorie.");
        }
        if (!dataTermineRicorrenza.isAfter(dataInizio)) {
            throw new ValidazioneException("La data di termine ricorrenza deve essere successiva alla data iniziale.");
        }
        if (LocalDateTime.of(dataInizio, fasciaOraria.getOraInizio()).isBefore(adesso)) {
            throw new ValidazioneException("Non e' possibile inserire una prenotazione nel passato.");
        }

        List<LocalDate> date = verificatore.generaDateRicorrenza(dataInizio, dataTermineRicorrenza);
        List<ConflittoPrenotazione> conflitti = verificatore.verifica(
                aula, docente, date, fasciaOraria, Collections.emptySet(), archivio.getPrenotazioni());
        if (!conflitti.isEmpty()) {
            throw new ConflittoPrenotazioneException("Conflitto rilevato nella serie ricorrente.", conflitti);
        }

        String idSerie = UUID.randomUUID().toString();
        String denomPulita = denominazione.trim();
        List<Prenotazione> create = new ArrayList<>();

        for (LocalDate d : date) {
            Prenotazione p = new Prenotazione(
                    UUID.randomUUID().toString(),
                    idSerie,
                    aula,
                    docente,
                    tipoAttivita,
                    denomPulita,
                    d,
                    fasciaOraria);
            create.add(p);
        }

        archivio.getPrenotazioni().addAll(create);
        return create;
    }

    /**
     * @brief Modifica una singola occorrenza escludendola dal controllo conflitti (RF12, RF06).
     */
    public Prenotazione modificaOccorrenza(
            String id,
            Aula nuovaAula,
            Docente nuovoDocente,
            TipoAttivita nuovoTipo,
            String nuovaDenominazione,
            LocalDate nuovaData,
            FasciaOraria nuovaFascia,
            LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {

        Prenotazione target = trovaPerId(id);
        validaParametriComuni(nuovaAula, nuovoDocente, nuovoTipo, nuovaDenominazione, nuovaFascia, adesso);
        if (nuovaData == null) {
            throw new ValidazioneException("La data della prenotazione e' obbligatoria.");
        }
        if (LocalDateTime.of(nuovaData, nuovaFascia.getOraInizio()).isBefore(adesso)) {
            throw new ValidazioneException("Non e' possibile spostare una prenotazione nel passato.");
        }

        Set<String> esclusi = Set.of(target.getId());
        List<ConflittoPrenotazione> conflitti = verificatore.verifica(
                nuovaAula, nuovoDocente, List.of(nuovaData), nuovaFascia, esclusi, archivio.getPrenotazioni());
        if (!conflitti.isEmpty()) {
            throw new ConflittoPrenotazioneException("Conflitto rilevato nella modifica.", conflitti);
        }

        Prenotazione aggiornata = new Prenotazione(
                target.getId(),
                target.getIdSerie(),
                nuovaAula,
                nuovoDocente,
                nuovoTipo,
                nuovaDenominazione.trim(),
                nuovaData,
                nuovaFascia);

        int idx = archivio.getPrenotazioni().indexOf(target);
        archivio.getPrenotazioni().set(idx, aggiornata);
        return aggiornata;
    }

    /**
     * @brief Modifica l'occorrenza selezionata e tutte le successive future della stessa serie (RF12).
     */
    public List<Prenotazione> modificaSerieFutura(
            String id,
            Aula nuovaAula,
            Docente nuovoDocente,
            TipoAttivita nuovoTipo,
            String nuovaDenominazione,
            FasciaOraria nuovaFascia,
            LocalDateTime adesso)
            throws ValidazioneException, ConflittoPrenotazioneException {

        Prenotazione riferimento = trovaPerId(id);
        if (!riferimento.isRicorrente()) {
            return List.of(modificaOccorrenza(
                    id, nuovaAula, nuovoDocente, nuovoTipo, nuovaDenominazione, riferimento.getData(), nuovaFascia, adesso));
        }

        validaParametriComuni(nuovaAula, nuovoDocente, nuovoTipo, nuovaDenominazione, nuovaFascia, adesso);

        List<Prenotazione> daModificare = new ArrayList<>();
        List<LocalDate> dateCoinvolte = new ArrayList<>();
        Set<String> esclusi = new HashSet<>();

        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (riferimento.getIdSerie().equals(p.getIdSerie())
                    && !p.getData().isBefore(riferimento.getData())
                    && p.isFuturaRispettoA(adesso)) {
                daModificare.add(p);
                dateCoinvolte.add(p.getData());
                esclusi.add(p.getId());
            }
        }

        if (daModificare.isEmpty()) {
            throw new ValidazioneException("Nessuna occorrenza futura modificabile trovata per la serie.");
        }

        List<ConflittoPrenotazione> conflitti = verificatore.verifica(
                nuovaAula, nuovoDocente, dateCoinvolte, nuovaFascia, esclusi, archivio.getPrenotazioni());
        if (!conflitti.isEmpty()) {
            throw new ConflittoPrenotazioneException("Conflitto rilevato nella modifica della serie.", conflitti);
        }

        String denomPulita = nuovaDenominazione.trim();
        List<Prenotazione> aggiornate = new ArrayList<>();

        for (Prenotazione vecchia : daModificare) {
            Prenotazione nuova = new Prenotazione(
                    vecchia.getId(),
                    vecchia.getIdSerie(),
                    nuovaAula,
                    nuovoDocente,
                    nuovoTipo,
                    denomPulita,
                    vecchia.getData(),
                    nuovaFascia);
            int idx = archivio.getPrenotazioni().indexOf(vecchia);
            archivio.getPrenotazioni().set(idx, nuova);
            aggiornate.add(nuova);
        }

        Collections.sort(aggiornate);
        return aggiornate;
    }

    /**
     * @brief Cancella una singola prenotazione (RF05.c).
     */
    public void cancellaOccorrenza(String id) throws ValidazioneException {
        Prenotazione target = trovaPerId(id);
        archivio.getPrenotazioni().remove(target);
    }

    /**
     * @brief Cancella l'occorrenza selezionata e tutte le future della stessa serie preservando lo storico passato (RF05.d).
     */
    public void cancellaSerieFutura(String id, LocalDateTime adesso) throws ValidazioneException {
        Prenotazione riferimento = trovaPerId(id);
        if (adesso == null) {
            throw new ValidazioneException("L'istante corrente e' obbligatorio.");
        }
        if (!riferimento.isRicorrente()) {
            archivio.getPrenotazioni().remove(riferimento);
            return;
        }

        String idSerie = riferimento.getIdSerie();
        LocalDate dataSoglia = riferimento.getData();

        archivio.getPrenotazioni().removeIf(p ->
                idSerie.equals(p.getIdSerie())
                        && !p.getData().isBefore(dataSoglia)
                        && p.isFuturaRispettoA(adesso));
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate cronologicamente (RF07.a).
     * @return Lista ordinata di prenotazioni.
     */
    public List<Prenotazione> elencaTutte() {
        return cerca(null);
    }
    
    /**
     * @brief Restituisce le prenotazioni che soddisfano il filtro ordinate cronologicamente (RF07, RF13).
     */
    public List<Prenotazione> cerca(FiltroPrenotazioni filtro) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (filtro == null || filtro.soddisfa(p)) {
                risultato.add(p);
            }
        }
        Collections.sort(risultato);
        return risultato;
    }

    /**
     * @brief Restituisce le prenotazioni future che soddisfano il filtro ordinate cronologicamente.
     */
    public List<Prenotazione> cercaFuture(FiltroPrenotazioni filtro, LocalDateTime adesso) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.isFuturaRispettoA(adesso) && (filtro == null || filtro.soddisfa(p))) {
                risultato.add(p);
            }
        }
        Collections.sort(risultato);
        return risultato;
    }

    /**
     * @brief Cancella tutte le prenotazioni future che soddisfano il filtro (usato nelle cancellazioni anagrafiche RF06.c).
     */
    public void cancellaFuture(FiltroPrenotazioni filtro, LocalDateTime adesso) {
        archivio.getPrenotazioni().removeIf(p ->
                p.isFuturaRispettoA(adesso) && (filtro == null || filtro.soddisfa(p)));
    }

    /**
     * @brief Restituisce le aule disponibili nella data e fascia oraria indicate, con eventuale capienza minima (RF04.c).
     */
    public List<Aula> cercaAuleLibere(LocalDate data, FasciaOraria fasciaOraria, Integer capienzaMinima, LocalDate oggi)
            throws ValidazioneException {
        if (data == null) {
            throw new ValidazioneException("La data per la ricerca aule libere e' obbligatoria.");
        }
        if (fasciaOraria == null) {
            throw new ValidazioneException("La fascia oraria per la ricerca aule libere e' obbligatoria.");
        }
        if (capienzaMinima != null && capienzaMinima <= 0) {
            throw new ValidazioneException("La capienza minima deve essere strettamente maggiore di zero.");
        }

        List<Aula> libere = new ArrayList<>();
        for (Aula aula : archivio.getAule().values()) {
            if (oggi != null) {
                aula.aggiornaStatoSeScaduto(oggi);
            }
            if (!aula.isDisponibileInData(data)) {
                continue;
            }
            if (capienzaMinima != null && aula.getCapienza() < capienzaMinima) {
                continue;
            }
            if (verificatore.isAulaLibera(aula, data, fasciaOraria, archivio.getPrenotazioni())) {
                libere.add(aula);
            }
        }
        return libere;
    }

    private Prenotazione trovaPerId(String id) throws ValidazioneException {
        if (id == null || id.isBlank()) {
            throw new ValidazioneException("L'identificativo della prenotazione e' obbligatorio.");
        }
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (id.equals(p.getId())) {
                return p;
            }
        }
        throw new ValidazioneException("Nessuna prenotazione trovata con id: " + id);
    }

    private void validaParametriComuni(
            Aula aula,
            Docente docente,
            TipoAttivita tipoAttivita,
            String denominazione,
            FasciaOraria fasciaOraria,
            LocalDateTime adesso) throws ValidazioneException {
        if (aula == null) {
            throw new ValidazioneException("L'aula e' obbligatoria.");
        }
        if (docente == null) {
            throw new ValidazioneException("Il docente responsabile e' obbligatorio.");
        }
        if (tipoAttivita == null) {
            throw new ValidazioneException("Il tipo di attivita' e' obbligatorio.");
        }
        if (denominazione == null || denominazione.isBlank()) {
            throw new ValidazioneException("La denominazione dell'attivita' e' obbligatoria.");
        }
        if (fasciaOraria == null) {
            throw new ValidazioneException("La fascia oraria e' obbligatoria.");
        }
        if (adesso == null) {
            throw new ValidazioneException("L'istante corrente e' obbligatorio.");
        }
    }
}