package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.RoomlyException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Comandi della sezione Prenotazioni: ricerca, aule libere, inserimento,
 * modifica, cancellazione ed esportazione CSV (RF04.c, RF05, RF07, RF12, RF13, RF15).
 */
public class PrenotazioniController {

    private final SistemaRoomly sistema;

    /**
     * @brief Crea il controller.
     * @param sistema facciata del package service
     */
    public PrenotazioniController(SistemaRoomly sistema) {
        this.sistema = sistema;
    }

    /**
     * @brief Cerca le prenotazioni con i filtri impostati (RF07, RF13).
     *
     * I campi vuoti o null non filtrano.
     * @param codiceAula codice dell'aula, oppure null
     * @param codiceDocente codice del docente, oppure null
     * @param dataDa prima data come inserita, eventualmente vuota
     * @param dataA ultima data come inserita, eventualmente vuota
     * @param tipoAttivita tipo di attività, oppure null
     * @return le prenotazioni trovate, in ordine cronologico
     * @throws ValidazioneException se una data non è nel formato corretto
     */
    public List<Prenotazione> onCerca(String codiceAula, String codiceDocente, String dataDa, String dataA,
                                      TipoAttivita tipoAttivita) throws ValidazioneException {
        LocalDate da = FormatoCampi.dataFacoltativa(dataDa, "Data da");
        LocalDate a = FormatoCampi.dataFacoltativa(dataA, "Data a");
        if (da != null && a != null && a.isBefore(da)) {
            throw new ValidazioneException("La data finale non può precedere la data iniziale.");
        }
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(codiceAula, codiceDocente, da, a, tipoAttivita);
        return sistema.cercaPrenotazioni(filtro);
    }

    /**
     * @brief Cerca le aule libere (RF04.c, UC01.a.1).
     * @param data data come inserita
     * @param oraInizio ora di inizio come inserita
     * @param oraFine ora di fine come inserita
     * @param capienzaMinima capienza minima come inserita, eventualmente vuota
     * @return le aule libere
     * @throws ValidazioneException se un campo non è valido
     */
    public List<Aula> onCercaAuleLibere(String data, String oraInizio, String oraFine, String capienzaMinima)
            throws ValidazioneException {
        LocalDate giorno = FormatoCampi.data(data, "Data");
        FasciaOraria fascia = FormatoCampi.fascia(oraInizio, oraFine);
        Integer capMin = (capienzaMinima == null || capienzaMinima.isBlank())
                ? null
                : FormatoCampi.intero(capienzaMinima, "Capienza minima");
        return sistema.cercaAuleLibere(giorno, fascia, capMin);
    }

    /**
     * @brief Inserisce una prenotazione singola (RF05.a, UC11).
     * @param codiceAula codice dell'aula
     * @param codiceDocente codice del docente
     * @param data data come inserita
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @param tipoAttivita tipo di attività
     * @param denominazione denominazione
     * @throws RoomlyException se i dati non sono validi, c'è un conflitto o il salvataggio non riesce
     */
    public void onInserisciSingola(String codiceAula, String codiceDocente, String data, String oraInizio,
                                   String oraFine, TipoAttivita tipoAttivita, String denominazione)
            throws RoomlyException {
        LocalDate giorno = FormatoCampi.data(data, "Data");
        FasciaOraria fascia = FormatoCampi.fascia(oraInizio, oraFine);
        sistema.inserisciPrenotazioneSingola(codiceAula, codiceDocente, tipoAttivita, denominazione, giorno, fascia);
    }

    /**
     * @brief Inserisce una serie settimanale (RF05.b, UC11, SD01).
     * @param codiceAula codice dell'aula
     * @param codiceDocente codice del docente
     * @param dataInizio data della prima occorrenza
     * @param dataTermine data di termine
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @param tipoAttivita tipo di attività
     * @param denominazione denominazione
     * @throws RoomlyException se i dati non sono validi, c'è un conflitto o il salvataggio non riesce
     */
    public void onInserisciRicorrente(String codiceAula, String codiceDocente, String dataInizio,
                                      String dataTermine, String oraInizio, String oraFine,
                                      TipoAttivita tipoAttivita, String denominazione) throws RoomlyException {
        LocalDate inizio = FormatoCampi.data(dataInizio, "Data di inizio");
        LocalDate termine = FormatoCampi.data(dataTermine, "Data di termine");
        FasciaOraria fascia = FormatoCampi.fascia(oraInizio, oraFine);
        sistema.inserisciPrenotazioneRicorrente(
                codiceAula, codiceDocente, tipoAttivita, denominazione, inizio, termine, fascia);
    }

    /**
     * @brief Modifica la sola occorrenza selezionata (RF12, UC12).
     * @param id identificativo della prenotazione
     * @param codiceAula codice della nuova aula
     * @param codiceDocente codice del nuovo docente
     * @param data nuova data
     * @param oraInizio nuova ora di inizio
     * @param oraFine nuova ora di fine
     * @param tipoAttivita nuovo tipo di attività
     * @param denominazione nuova denominazione
     * @throws RoomlyException se i dati non sono validi, c'è un conflitto o il salvataggio non riesce
     */
    public void onModificaOccorrenza(String id, String codiceAula, String codiceDocente, String data,
                                     String oraInizio, String oraFine, TipoAttivita tipoAttivita,
                                     String denominazione) throws RoomlyException {
        LocalDate giorno = FormatoCampi.data(data, "Data");
        FasciaOraria fascia = FormatoCampi.fascia(oraInizio, oraFine);
        sistema.modificaOccorrenza(id, codiceAula, codiceDocente, tipoAttivita, denominazione, giorno, fascia);
    }

    /**
     * @brief Modifica tutte le occorrenze future della serie (RF05.c, RF12).
     * @param id identificativo di un'occorrenza della serie
     * @param codiceAula codice della nuova aula
     * @param codiceDocente codice del nuovo docente
     * @param oraInizio nuova ora di inizio
     * @param oraFine nuova ora di fine
     * @param tipoAttivita nuovo tipo di attività
     * @param denominazione nuova denominazione
     * @throws RoomlyException se i dati non sono validi, c'è un conflitto o il salvataggio non riesce
     */
    public void onModificaSerieFutura(String id, String codiceAula, String codiceDocente, String oraInizio,
                                      String oraFine, TipoAttivita tipoAttivita, String denominazione)
            throws RoomlyException {
        FasciaOraria fascia = FormatoCampi.fascia(oraInizio, oraFine);
        sistema.modificaSerieFutura(id, codiceAula, codiceDocente, tipoAttivita, denominazione, fascia);
    }

    /**
     * @brief Cancella la sola occorrenza selezionata (RF05.d, UC13).
     * @param id identificativo della prenotazione
     * @throws RoomlyException se la prenotazione non esiste o il salvataggio non riesce
     */
    public void onCancellaOccorrenza(String id) throws RoomlyException {
        sistema.cancellaOccorrenza(id);
    }

    /**
     * @brief Cancella tutte le occorrenze future della serie (RF05.d, UC13).
     * @param id identificativo di un'occorrenza della serie
     * @throws RoomlyException se la prenotazione non esiste o il salvataggio non riesce
     */
    public void onCancellaSerieFutura(String id) throws RoomlyException {
        sistema.cancellaSerieFutura(id);
    }

    /**
     * @brief Esporta tutte le prenotazioni in un file CSV (RF15).
     * @param destinazione file scelto dall'utente
     * @throws RoomlyException se la scrittura non riesce
     */
    public void onEsportaCSV(Path destinazione) throws RoomlyException {
        sistema.esportaPrenotazioniCSV(destinazione);
    }
}