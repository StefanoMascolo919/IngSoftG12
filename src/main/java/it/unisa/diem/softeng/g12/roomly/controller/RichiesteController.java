package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.RoomlyException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Comandi della sezione Richieste: invio da parte del Docente,
 * approvazione e rifiuto da parte dell'Operatore (RF10, RF11).
 */
public class RichiesteController {

    private final SistemaRoomly sistema;

    /**
     * @brief Crea il controller.
     * @param sistema facciata del package service
     */
    public RichiesteController(SistemaRoomly sistema) {
        this.sistema = sistema;
    }

    /**
     * @brief Invia una richiesta singola o ricorrente a nome del Docente autenticato (RF10, UC03).
     * @param codiceAula codice dell'aula
     * @param dataInizio data della prima occorrenza
     * @param dataTermine data di termine, vuota per una richiesta singola
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @param tipoAttivita tipo di attività
     * @param denominazione denominazione
     * @throws RoomlyException se i dati non sono validi, c'è un conflitto o il salvataggio non riesce
     */
    public void onInviaRichiesta(String codiceAula, String dataInizio, String dataTermine, String oraInizio,
                                 String oraFine, TipoAttivita tipoAttivita, String denominazione)
            throws RoomlyException {
        LocalDate inizio = FormatoCampi.data(dataInizio, "Data di inizio");
        LocalDate termine = FormatoCampi.dataFacoltativa(dataTermine, "Data di termine");
        FasciaOraria fascia = FormatoCampi.fascia(oraInizio, oraFine);
        sistema.inviaRichiesta(codiceAula, tipoAttivita, denominazione, inizio, termine, fascia);
    }

    /**
     * @brief Elenca le richieste del Docente autenticato (RF10.c).
     * @return le richieste con il loro stato
     * @throws RoomlyException se l'utente corrente non è un Docente
     */
    public List<RichiestaPrenotazione> onElencaMieRichieste() throws RoomlyException {
        return sistema.elencaRichiesteDocente();
    }

    /**
     * @brief Elenca le richieste «In attesa» (RF11.a).
     * @return le richieste in attesa
     * @throws RoomlyException se l'utente corrente non è l'Operatore
     */
    public List<RichiestaPrenotazione> onElencaInAttesa() throws RoomlyException {
        return sistema.elencaRichiesteInAttesa();
    }

    /**
     * @brief Approva una richiesta (RF11.b, UC17).
     * @param id identificativo della richiesta
     * @throws RoomlyException se la richiesta non è «In attesa», c'è un conflitto o il salvataggio non riesce
     */
    public void onApprova(String id) throws RoomlyException {
        sistema.approvaRichiesta(id);
    }

    /**
     * @brief Rifiuta una richiesta (RF11.c).
     * @param id identificativo della richiesta
     * @throws RoomlyException se la richiesta non è «In attesa» o il salvataggio non riesce
     */
    public void onRifiuta(String id) throws RoomlyException {
        sistema.rifiutaRichiesta(id);
    }
}