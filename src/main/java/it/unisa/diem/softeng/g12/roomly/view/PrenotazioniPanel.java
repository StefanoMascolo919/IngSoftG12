package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import java.io.File;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

/**
 * @brief Sezione Prenotazioni: elenco cronologico con filtri; per l'Operatore
 * inserimento singolo o ricorrente, modifica e cancellazione dell'occorrenza o
 * della serie futura, esportazione CSV (RF05, RF06, RF07, RF12, RF13, RF15).
 */
public class PrenotazioniPanel extends BorderPane {

    private final PrenotazioniController prenotazioniController;
    private final AnagraficheController anagraficheController;

    private final TableView<Prenotazione> tabella = new TableView<>();
    private final TextField filtroAula = new TextField();
    private final TextField filtroDocente = new TextField();
    private final TextField filtroDa = new TextField();
    private final TextField filtroA = new TextField();
    private final ComboBox<TipoAttivita> filtroTipo = new ComboBox<>();
    private final FlowPane comandiOperatore;

    /**
     * @brief Crea la sezione.
     * @param prenotazioniController controller delle prenotazioni
     * @param anagraficheController controller di docenti e aule
     */
    public PrenotazioniPanel(PrenotazioniController prenotazioniController, AnagraficheController anagraficheController) {
        this.prenotazioniController = prenotazioniController;
        this.anagraficheController = anagraficheController;

        filtroAula.setPromptText("Codice aula");
        filtroDocente.setPromptText("Codice docente");
        filtroDa.setPromptText("Dal gg/mm/aaaa");
        filtroA.setPromptText("Al gg/mm/aaaa");
        filtroTipo.getItems().setAll(TipoAttivita.values());
        filtroTipo.setPromptText("Tutti i tipi");
        Button cerca = new Button("Filtra");
        Button azzera = new Button("Azzera filtri");
        cerca.setOnAction(e -> aggiornaElenco());
        azzera.setOnAction(e -> {
            filtroAula.clear();
            filtroDocente.clear();
            filtroDa.clear();
            filtroA.clear();
            filtroTipo.setValue(null);
            aggiornaElenco();
        });
        HBox filtri = new HBox(8, filtroAula, filtroDocente, filtroDa, filtroA, filtroTipo, cerca, azzera);
        filtri.setAlignment(Pos.CENTER_LEFT);

        tabella.getColumns().add(MainFrame.colonna("Data", (Prenotazione p) -> p.getData().format(MainFrame.FORMATO_DATA)));
        tabella.getColumns().add(MainFrame.colonna("Orario", Prenotazione::getFasciaOraria));
        tabella.getColumns().add(MainFrame.colonna("Aula", (Prenotazione p) -> p.getAula().getCodiceIdentificativo()));
        tabella.getColumns().add(MainFrame.colonna("Docente", (Prenotazione p) -> p.getDocente().getCognome() + " " + p.getDocente().getNome()));
        tabella.getColumns().add(MainFrame.colonna("Tipo", Prenotazione::getTipoAttivita));
        tabella.getColumns().add(MainFrame.colonna("Denominazione", Prenotazione::getDenominazione));
        tabella.getColumns().add(MainFrame.colonna("Serie", (Prenotazione p) -> p.isRicorrente() ? "sì" : ""));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessuna prenotazione"));

        Button singola = new Button("Nuova prenotazione");
        Button ricorrente = new Button("Nuova serie settimanale");
        Button modificaOcc = new Button("Modifica occorrenza");
        Button modificaSerie = new Button("Modifica serie futura");
        Button cancellaOcc = new Button("Cancella occorrenza");
        Button cancellaSerie = new Button("Cancella serie futura");
        Button esporta = new Button("Esporta CSV");
        singola.setOnAction(e -> nuovaSingola());
        ricorrente.setOnAction(e -> nuovaRicorrente());
        modificaOcc.setOnAction(e -> modificaOccorrenza());
        modificaSerie.setOnAction(e -> modificaSerieFutura());
        cancellaOcc.setOnAction(e -> cancellaOccorrenza());
        cancellaSerie.setOnAction(e -> cancellaSerieFutura());
        esporta.setOnAction(e -> esportaCSV());
        comandiOperatore = new FlowPane(8, 8, singola, ricorrente, modificaOcc, modificaSerie, cancellaOcc, cancellaSerie, esporta);

        setPadding(new Insets(10));
        setTop(filtri);
        setCenter(tabella);
        setBottom(comandiOperatore);
        BorderPane.setMargin(tabella, new Insets(8, 0, 8, 0));
        MainFrame.mostra(comandiOperatore, false);
    }

    /**
     * @brief Ricarica i dati mostrati chiedendoli al controller.
     */
    public void aggiornaElenco() {
        MainFrame.leggi(() -> prenotazioniController.onCerca(filtroAula.getText(), filtroDocente.getText(),
                filtroDa.getText(), filtroA.getText(), filtroTipo.getValue()))
                .ifPresent(elenco -> tabella.getItems().setAll(elenco));
    }

    /**
     * @brief Mostra o nasconde i comandi in base al ruolo corrente.
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        MainFrame.mostra(comandiOperatore, ruolo == Ruolo.OPERATORE);
    }

    private void nuovaSingola() {
        MainFrame.chiediCampi("Nuova prenotazione",
                List.of("Codice aula", "Codice docente", "Data", "Ora inizio", "Ora fine", "Tipo di attività", "Denominazione"), null)
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> prenotazioniController.onInserisciSingola(v.get(0), v.get(1), v.get(2),
                            v.get(3), v.get(4), TipoAttivita.valueOf(v.get(5)), v.get(6)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void nuovaRicorrente() {
        MainFrame.chiediCampi("Nuova serie settimanale (stesso giorno e orario ogni settimana)",
                List.of("Codice aula", "Codice docente", "Data prima lezione", "Data termine", "Ora inizio", "Ora fine",
                        "Tipo di attività", "Denominazione"), null)
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> prenotazioniController.onInserisciRicorrente(v.get(0), v.get(1), v.get(2),
                            v.get(3), v.get(4), v.get(5), TipoAttivita.valueOf(v.get(6)), v.get(7)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void modificaOccorrenza() {
        Prenotazione p = selezionata();
        if (p == null) {
            return;
        }
        MainFrame.chiediCampi("Modifica questa occorrenza",
                List.of("Codice aula", "Codice docente", "Data", "Ora inizio", "Ora fine", "Tipo di attività", "Denominazione"),
                List.of(p.getAula().getCodiceIdentificativo(), p.getDocente().getCodiceIdentificativo(),
                        p.getData().format(MainFrame.FORMATO_DATA), p.getFasciaOraria().getOraInizio().toString(),
                        p.getFasciaOraria().getOraFine().toString(), p.getTipoAttivita().name(), p.getDenominazione()))
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> prenotazioniController.onModificaOccorrenza(p.getId(), v.get(0), v.get(1),
                            v.get(2), v.get(3), v.get(4), TipoAttivita.valueOf(v.get(5)), v.get(6)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void modificaSerieFutura() {
        Prenotazione p = selezionataDiSerie();
        if (p == null) {
            return;
        }
        MainFrame.chiediCampi("Modifica questa e le successive occorrenze della serie",
                List.of("Codice aula", "Codice docente", "Ora inizio", "Ora fine", "Tipo di attività", "Denominazione"),
                List.of(p.getAula().getCodiceIdentificativo(), p.getDocente().getCodiceIdentificativo(),
                        p.getFasciaOraria().getOraInizio().toString(), p.getFasciaOraria().getOraFine().toString(),
                        p.getTipoAttivita().name(), p.getDenominazione()))
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> prenotazioniController.onModificaSerieFutura(p.getId(), v.get(0), v.get(1),
                            v.get(2), v.get(3), TipoAttivita.valueOf(v.get(4)), v.get(5)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void cancellaOccorrenza() {
        Prenotazione p = selezionata();
        if (p != null && MainFrame.chiediConferma("Cancellare la prenotazione del "
                + p.getData().format(MainFrame.FORMATO_DATA) + " in aula " + p.getAula().getCodiceIdentificativo() + "?")
                && MainFrame.esegui(() -> prenotazioniController.onCancellaOccorrenza(p.getId()))) {
            aggiornaElenco();
        }
    }

    private void cancellaSerieFutura() {
        Prenotazione p = selezionataDiSerie();
        if (p != null && MainFrame.chiediConferma("Cancellare questa occorrenza e tutte le successive della serie?")
                && MainFrame.esegui(() -> prenotazioniController.onCancellaSerieFutura(p.getId()))) {
            aggiornaElenco();
        }
    }

    private void esportaCSV() {
        FileChooser scelta = new FileChooser();
        scelta.setTitle("Esporta le prenotazioni");
        scelta.setInitialFileName("prenotazioni.csv");
        scelta.getExtensionFilters().add(new FileChooser.ExtensionFilter("File CSV", "*.csv"));
        File file = scelta.showSaveDialog(getScene().getWindow());
        if (file != null && MainFrame.esegui(() -> prenotazioniController.onEsportaCSV(file.toPath()))) {
            MainFrame.mostraInfo("Prenotazioni esportate in " + file.getName());
        }
    }

    private Prenotazione selezionata() {
        Prenotazione p = tabella.getSelectionModel().getSelectedItem();
        if (p == null) {
            MainFrame.mostraErrore("Seleziona una prenotazione nella tabella.");
        }
        return p;
    }

    private Prenotazione selezionataDiSerie() {
        Prenotazione p = selezionata();
        if (p != null && !p.isRicorrente()) {
            MainFrame.mostraErrore("La prenotazione selezionata non fa parte di una serie.");
            return null;
        }
        return p;
    }
}