package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * @brief Sezione Docenti: elenco ordinato e ricerca; per l'Operatore inserimento
 * con password provvisoria, modifica e cancellazione (RF01, RF02).
 */
public class DocentiPanel extends BorderPane {

    private final AnagraficheController anagraficheController;
    private final TableView<Docente> tabella = new TableView<>();
    private final TextField ricerca = new TextField();
    private final HBox comandiOperatore;

    /**
     * @brief Crea la sezione.
     * @param anagraficheController controller di docenti e aule
     */
    public DocentiPanel(AnagraficheController anagraficheController) {
        this.anagraficheController = anagraficheController;

        ricerca.setPromptText("Cerca per cognome o codice (vuoto = tutti)");
        ricerca.setOnAction(e -> aggiornaElenco());
        Button cerca = new Button("Cerca");
        cerca.setOnAction(e -> aggiornaElenco());
        HBox barraRicerca = new HBox(8, ricerca, cerca);
        HBox.setHgrow(ricerca, Priority.ALWAYS);

        tabella.getColumns().add(MainFrame.colonna("Codice", Docente::getCodiceIdentificativo));
        tabella.getColumns().add(MainFrame.colonna("Cognome", Docente::getCognome));
        tabella.getColumns().add(MainFrame.colonna("Nome", Docente::getNome));
        tabella.getColumns().add(MainFrame.colonna("E-mail", Docente::getEmail));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new javafx.scene.control.Label("Nessun docente"));

        Button nuovo = new Button("Nuovo docente");
        Button modifica = new Button("Modifica");
        Button elimina = new Button("Elimina");
        nuovo.setOnAction(e -> nuovo());
        modifica.setOnAction(e -> modifica());
        elimina.setOnAction(e -> elimina());
        comandiOperatore = new HBox(8, nuovo, modifica, elimina);

        setPadding(new Insets(10));
        setTop(barraRicerca);
        setCenter(tabella);
        setBottom(comandiOperatore);
        BorderPane.setMargin(tabella, new Insets(8, 0, 8, 0));
        MainFrame.mostra(comandiOperatore, false);
    }

    /**
     * @brief Ricarica i dati mostrati chiedendoli al controller.
     */
    public void aggiornaElenco() {
        MainFrame.leggi(() -> anagraficheController.onCercaDocenti(ricerca.getText()))
                .ifPresent(elenco -> tabella.getItems().setAll(elenco));
    }

    /**
     * @brief Mostra o nasconde i comandi in base al ruolo corrente.
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        MainFrame.mostra(comandiOperatore, ruolo == Ruolo.OPERATORE);
    }

    private void nuovo() {
        MainFrame.chiediCampi("Nuovo docente",
                List.of("Codice identificativo", "Nome", "Cognome", "E-mail", "Password provvisoria"), null)
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> anagraficheController.onInserisciDocente(
                            v.get(0), v.get(1), v.get(2), v.get(3), v.get(4)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void modifica() {
        Docente d = selezionato();
        if (d == null) {
            return;
        }
        MainFrame.chiediCampi("Modifica docente " + d.getCodiceIdentificativo(),
                List.of("Nome", "Cognome", "E-mail"), List.of(d.getNome(), d.getCognome(), d.getEmail()))
                .ifPresent(v -> {
                    if (MainFrame.esegui(() -> anagraficheController.onModificaDocente(
                            d.getCodiceIdentificativo(), v.get(0), v.get(1), v.get(2)))) {
                        aggiornaElenco();
                    }
                });
    }

    private void elimina() {
        Docente d = selezionato();
        if (d == null) {
            return;
        }
        String codice = d.getCodiceIdentificativo();
        MainFrame.leggi(() -> anagraficheController.onImpattiDocente(codice)).ifPresent(impatti -> {
            String domanda = "Eliminare il docente " + d.getCognome() + " " + d.getNome() + "?"
                    + MainFrame.avvisoImpatti(impatti);
            if (MainFrame.chiediConferma(domanda)
                    && MainFrame.esegui(() -> anagraficheController.onCancellaDocente(codice))) {
                aggiornaElenco();
            }
        });
    }

    private Docente selezionato() {
        Docente d = tabella.getSelectionModel().getSelectedItem();
        if (d == null) {
            MainFrame.mostraErrore("Seleziona un docente nella tabella.");
        }
        return d;
    }
}