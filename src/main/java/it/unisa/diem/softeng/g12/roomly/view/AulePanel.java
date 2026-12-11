package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * @brief Sezione Aule: elenco, ricerca, aule libere; per l'Operatore inserimento,
 * modifica, cancellazione, indisponibilità e ripristino (RF03, RF04, RF14).
 */
public class AulePanel extends BorderPane {

    private final AnagraficheController anagraficheController;
    private final PrenotazioniController prenotazioniController;

    private final TableView<Aula> tabella = new TableView<>();
    private final Label titoloElenco = new Label("Tutte le aule");
    private final TextField testo = new TextField();
    private final TextField capienza = new TextField();
    private final TextField dataLibere = new TextField();
    private final TextField oraInizio = new TextField();
    private final TextField oraFine = new TextField();
    private final TextField capienzaLibere = new TextField();
    private final HBox comandiOperatore;

    /**
     * @brief Crea la sezione.
     * @param anagraficheController controller di docenti e aule
     * @param prenotazioniController controller usato per la ricerca delle aule libere
     */
    public AulePanel(AnagraficheController anagraficheController, PrenotazioniController prenotazioniController) {
        this.anagraficheController = anagraficheController;
        this.prenotazioniController = prenotazioniController;

        // Riga 1: ricerca per testo e capienza (RF04.a-b)
        testo.setPromptText("Nome o codice (vuoto = tutte)");
        capienza.setPromptText("Capienza minima");
        capienza.setPrefColumnCount(8);
        Button cerca = new Button("Cerca");
        cerca.setOnAction(e -> aggiornaElenco());
        testo.setOnAction(e -> aggiornaElenco());
        HBox rigaRicerca = new HBox(8, testo, capienza, cerca);
        HBox.setHgrow(testo, Priority.ALWAYS);

        // Riga 2: aule libere in una data e fascia (RF04.c)
        dataLibere.setPromptText("gg/mm/aaaa");
        oraInizio.setPromptText("dalle hh:mm");
        oraFine.setPromptText("alle hh:mm");
        capienzaLibere.setPromptText("Capienza minima");
        dataLibere.setPrefColumnCount(9);
        oraInizio.setPrefColumnCount(7);
        oraFine.setPrefColumnCount(7);
        capienzaLibere.setPrefColumnCount(8);
        Button cercaLibere = new Button("Aule libere");
        cercaLibere.setOnAction(e -> cercaAuleLibere());
        HBox rigaLibere = new HBox(8, new Label("Aule libere il"), dataLibere, oraInizio, oraFine, capienzaLibere, cercaLibere);
        rigaLibere.setAlignment(Pos.CENTER_LEFT);

        titoloElenco.setStyle("-fx-font-weight: bold;");
        VBox alto = new VBox(8, rigaRicerca, rigaLibere, titoloElenco);

        tabella.getColumns().add(MainFrame.colonna("Codice", Aula::getCodiceIdentificativo));
        tabella.getColumns().add(MainFrame.colonna("Nome", Aula::getNome));
        tabella.getColumns().add(MainFrame.colonna("Edificio", Aula::getEdificio));
        tabella.getColumns().add(MainFrame.colonna("Piano", Aula::getPiano));
        tabella.getColumns().add(MainFrame.colonna("Capienza", Aula::getCapienza));
        tabella.getColumns().add(MainFrame.colonna("Dotazioni", Aula::getNoteDotazioni));
        tabella.getColumns().add(MainFrame.colonna("Stato", AulePanel::descriviStato));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessuna aula"));

        Button nuova = new Button("Nuova aula");
        Button modifica = new Button("Modifica");
        Button elimina = new Button("Elimina");
        Button indisponibile = new Button("Imposta non disponibile");
        Button ripristina = new Button("Ripristina disponibilità");
        nuova.setOnAction(e -> nuova());
        modifica.setOnAction(e -> modifica());
        elimina.setOnAction(e -> elimina());
        indisponibile.setOnAction(e -> impostaIndisponibile());
        ripristina.setOnAction(e -> ripristina());
        comandiOperatore = new HBox(8, nuova, modifica, elimina, indisponibile, ripristina);

        setPadding(new Insets(10));
        setTop(alto);
        setCenter(tabella);
        setBottom(comandiOperatore);
        BorderPane.setMargin(tabella, new Insets(8, 0, 8, 0));
        MainFrame.mostra(comandiOperatore, false);
    }

    /**
     * @brief Ricarica i dati mostrati chiedendoli al controller.
     */
    public void aggiornaElenco() {
        MainFrame.leggi(() -> anagraficheController.onCercaAule(testo.getText(), capienza.getText()))
                .ifPresent(elenco -> {
                    tabella.getItems().setAll(elenco);
                    titoloElenco.setText("Aule trovate: " + elenco.size());
                });
    }

    /**
     * @brief Mostra o nasconde i comandi in base al ruolo corrente.
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        MainFrame.mostra(comandiOperatore, ruolo == Ruolo.OPERATORE);
    }

    private void cercaAuleLibere() {
        MainFrame.leggi(() -> prenotazioniController.onCercaAuleLibere(
                dataLibere.getText(), oraInizio.getText(), oraFine.getText(), capienzaLibere.getText()))
                .ifPresent(elenco -> {
                    tabella.getItems().setAll(elenco);
                    titoloElenco.setText("Aule libere il " + dataLibere.getText() + " dalle " + oraInizio.getText()
                            + " alle " + oraFine.getText() + ": " + elenco.size());
                });
    }

    private void nuova() {
        MainFrame.chiediCampi("Nuova aula (lascia vuota la data di ripristino se l'aula è disponibile)",
                List.of("Codice identificativo", "Nome", "Edificio", "Piano", "Capienza", "Note sulle dotazioni",
                        "Data di ripristino"), null)
                .ifPresent(v -> {
                    StatoAula stato = v.get(6).isBlank() ? StatoAula.DISPONIBILE : StatoAula.NON_DISPONIBILE;
                    if (MainFrame.esegui(() -> anagraficheController.onInserisciAula(
                            v.get(0), v.get(1), v.get(2), v.get(3), v.get(4), v.get(5), stato, v.get(6)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void modifica() {
        Aula a = selezionata();
        if (a == null) {
            return;
        }
        MainFrame.chiediCampi("Modifica aula " + a.getCodiceIdentificativo(),
                List.of("Nome", "Edificio", "Piano", "Capienza", "Note sulle dotazioni"),
                List.of(a.getNome(), a.getEdificio(), a.getPiano(), String.valueOf(a.getCapienza()),
                        a.getNoteDotazioni() == null ? "" : a.getNoteDotazioni()))
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> anagraficheController.onModificaAula(
                            a.getCodiceIdentificativo(), v.get(0), v.get(1), v.get(2), v.get(3), v.get(4)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void elimina() {
        Aula a = selezionata();
        if (a == null) {
            return;
        }
        String codice = a.getCodiceIdentificativo();
        MainFrame.leggi(() -> anagraficheController.onImpattiAula(codice)).ifPresent(impatti -> {
            if (MainFrame.chiediConferma("Eliminare l'aula " + codice + "?" + MainFrame.avvisoImpatti(impatti))
                    && MainFrame.esegui(() -> anagraficheController.onCancellaAula(codice))) {
                aggiornaElenco();
            }
        });
    }

    private void impostaIndisponibile() {
        Aula a = selezionata();
        if (a == null) {
            return;
        }
        String codice = a.getCodiceIdentificativo();
        MainFrame.chiediCampi("Rendere non disponibile l'aula " + codice
                + " (lascia vuota la data se non sai quando tornerà disponibile)", List.of("Data di ripristino"), null)
                .ifPresent(v -> {
                    String data = v.get(0);
                    String periodo = data.isBlank() ? " a tempo indeterminato" : ", con ripristino il " + data.trim();
                    MainFrame.leggi(() -> anagraficheController.onImpattiIndisponibilita(codice, data))
                            .ifPresent(impatti -> {
                                if (!impatti.hasImpatti() || MainFrame.chiediConferma(
                                        "Rendere l'aula " + codice + " non disponibile" + periodo + "?"                                        + MainFrame.avvisoImpatti(impatti))) {
                                    if (MainFrame.esegui(() -> anagraficheController.onImpostaIndisponibilita(codice, data))) {
                                        aggiornaElenco();
                                    }
                                }
                            });
                });
    }

    private void ripristina() {
        Aula a = selezionata();
        if (a != null && MainFrame.esegui(() -> anagraficheController.onRipristinaDisponibilita(a.getCodiceIdentificativo()))) {
            aggiornaElenco();
        }
    }

    private Aula selezionata() {
        Aula a = tabella.getSelectionModel().getSelectedItem();
        if (a == null) {
            MainFrame.mostraErrore("Seleziona un'aula nella tabella.");
        }
        return a;
    }

    private static String descriviStato(Aula a) {
        if (a.getStato() == StatoAula.NON_DISPONIBILE && a.getDataRipristino() != null) {
            return "Non disponibile (ripristino il " + a.getDataRipristino().format(MainFrame.FORMATO_DATA) + ")";
        }
        return a.getStato() == StatoAula.NON_DISPONIBILE ? "Non disponibile" : "Disponibile";
    }
}