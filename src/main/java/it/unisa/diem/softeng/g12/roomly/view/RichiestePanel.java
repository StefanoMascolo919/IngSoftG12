package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

/**
 * @brief Sezione Richieste: per il Docente le proprie richieste e l'invio di una
 * nuova richiesta; per l'Operatore le richieste in attesa con Approva e Rifiuta
 * (RF10, RF11). Non visibile allo Studente.
 */
public class RichiestePanel extends BorderPane {

    private final RichiesteController richiesteController;

    private final TableView<RichiestaPrenotazione> tabella = new TableView<>();
    private final Label titolo = new Label();
    private final TableColumn<RichiestaPrenotazione, String> colonnaDocente =
            MainFrame.colonna("Docente", (RichiestaPrenotazione r) -> r.getDocente().getCognome() + " " + r.getDocente().getNome());
    private final HBox comandiDocente;
    private final HBox comandiOperatore;
    private Ruolo ruolo = Ruolo.STUDENTE;

    /**
     * @brief Crea la sezione.
     * @param richiesteController controller delle richieste
     */
    public RichiestePanel(RichiesteController richiesteController) {
        this.richiesteController = richiesteController;

        titolo.setStyle("-fx-font-weight: bold;");
        tabella.getColumns().add(colonnaDocente);
        tabella.getColumns().add(MainFrame.colonna("Aula", (RichiestaPrenotazione r) -> r.getAula().getCodiceIdentificativo()));
        tabella.getColumns().add(MainFrame.colonna("Dal", (RichiestaPrenotazione r) -> r.getDataInizio().format(MainFrame.FORMATO_DATA)));
        tabella.getColumns().add(MainFrame.colonna("Al", (RichiestaPrenotazione r) -> r.isRicorrente()
                ? r.getDataTermineRicorrenza().format(MainFrame.FORMATO_DATA) : ""));
        tabella.getColumns().add(MainFrame.colonna("Orario", RichiestaPrenotazione::getFasciaOraria));
        tabella.getColumns().add(MainFrame.colonna("Tipo", RichiestaPrenotazione::getTipoAttivita));
        tabella.getColumns().add(MainFrame.colonna("Denominazione", RichiestaPrenotazione::getDenominazione));
        tabella.getColumns().add(MainFrame.colonna("Stato", RichiestePanel::descriviStato));        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessuna richiesta"));

        Button nuova = new Button("Nuova richiesta");
        nuova.setOnAction(e -> nuovaRichiesta());
        comandiDocente = new HBox(8, nuova);

        Button approva = new Button("Approva");
        Button rifiuta = new Button("Rifiuta");
        approva.setOnAction(e -> approva());
        rifiuta.setOnAction(e -> rifiuta());
        comandiOperatore = new HBox(8, approva, rifiuta);

        setPadding(new Insets(10));
        setTop(titolo);
        setCenter(tabella);
        setBottom(new HBox(8, comandiDocente, comandiOperatore));
        BorderPane.setMargin(tabella, new Insets(8, 0, 8, 0));
        aggiornaPerRuolo(Ruolo.STUDENTE);
    }

    /**
     * @brief Ricarica i dati mostrati chiedendoli al controller.
     */
    public void aggiornaElenco() {
        if (ruolo == Ruolo.DOCENTE) {
            MainFrame.leggi(richiesteController::onElencaMieRichieste).ifPresent(l -> tabella.getItems().setAll(l));
        } else if (ruolo == Ruolo.OPERATORE) {
            MainFrame.leggi(richiesteController::onElencaInAttesa).ifPresent(l -> tabella.getItems().setAll(l));
        } else {
            tabella.getItems().clear();
        }
    }

    /**
     * @brief Mostra o nasconde i comandi in base al ruolo corrente.
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
        titolo.setText(ruolo == Ruolo.OPERATORE ? "Richieste in attesa" : "Le mie richieste");
        colonnaDocente.setVisible(ruolo == Ruolo.OPERATORE);
        MainFrame.mostra(comandiDocente, ruolo == Ruolo.DOCENTE);
        MainFrame.mostra(comandiOperatore, ruolo == Ruolo.OPERATORE);
    }

    private void nuovaRichiesta() {
        MainFrame.chiediCampi("Nuova richiesta (lascia vuota la data termine per una richiesta singola)",
                List.of("Codice aula", "Data inizio", "Data termine", "Ora inizio", "Ora fine", "Tipo di attività", "Denominazione"), null)
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> richiesteController.onInviaRichiesta(v.get(0), v.get(1), v.get(2),
                            v.get(3), v.get(4), TipoAttivita.valueOf(v.get(5)), v.get(6)))) {
                        MainFrame.mostraInfo("Richiesta inviata: resta in attesa finché l'Operatore non la valuta.");
                        aggiornaElenco();
                    }
                });
    }

    private void approva() {
        RichiestaPrenotazione r = selezionata();
        if (r == null) {
            return;
        }
        if (MainFrame.esegui(() -> richiesteController.onApprova(r.getId()))) {
            MainFrame.mostraInfo("Richiesta approvata: la prenotazione è stata registrata.");
        }
        // Si ricarica comunque: una richiesta scaduta viene rifiutata anche se l'approvazione non riesce (RF11.d)
        aggiornaElenco();
    }

    private void rifiuta() {
        RichiestaPrenotazione r = selezionata();
        if (r != null && MainFrame.chiediConferma("Rifiutare la richiesta di " + r.getDocente().getCognome() + "?")
                && MainFrame.esegui(() -> richiesteController.onRifiuta(r.getId()))) {
            aggiornaElenco();
        }
    }

    private RichiestaPrenotazione selezionata() {
        RichiestaPrenotazione r = tabella.getSelectionModel().getSelectedItem();
        if (r == null) {
            MainFrame.mostraErrore("Seleziona una richiesta nella tabella.");
        }
        return r;
    }
    
    private static String descriviStato(RichiestaPrenotazione r) {
        switch (r.getStato()) {
            case IN_ATTESA:
                return "In attesa";
            case APPROVATA:
                return "Approvata";
            default:
                return "Rifiutata";
        }
    }
}