package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.AuthController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RiepilogoImpatti;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.RoomlyException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * @brief Finestra principale di ROOMLY (sezione 7 del design).
 *
 * Contiene una barra superiore con il ruolo corrente e i comandi di accesso
 * (RNF01) e quattro sezioni: Aule, Docenti, Prenotazioni e Richieste.
 * A ogni login o logout mostra solo i comandi permessi al ruolo; i permessi
 * sono comunque verificati da SistemaRoomly (RNF02).
 */
public class MainFrame extends BorderPane {

    /** Formato con cui la view mostra le date (lo stesso che i controller accettano). */
    static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AuthController authController;
    private final AulePanel aulePanel;
    private final DocentiPanel docentiPanel;
    private final PrenotazioniPanel prenotazioniPanel;
    private final RichiestePanel richiestePanel;
    private final TabPane sezioni;
    private final Tab tabRichieste;

    private final Label etichettaRuolo = new Label();
    private final Button accedi = new Button("Accedi");
    private final Button cambiaPassword = new Button("Cambia password");
    private final Button esci = new Button("Esci");

    /**
     * @brief Crea la finestra principale e le quattro sezioni.
     * @param authController controller dei comandi di accesso
     * @param anagraficheController controller di docenti e aule
     * @param prenotazioniController controller delle prenotazioni
     * @param richiesteController controller delle richieste
     */
    public MainFrame(AuthController authController, AnagraficheController anagraficheController,
                     PrenotazioniController prenotazioniController, RichiesteController richiesteController) {
        this.authController = authController;
        this.aulePanel = new AulePanel(anagraficheController, prenotazioniController);
        this.docentiPanel = new DocentiPanel(anagraficheController);
        this.prenotazioniPanel = new PrenotazioniPanel(prenotazioniController, anagraficheController);
        this.richiestePanel = new RichiestePanel(richiesteController);
        this.tabRichieste = new Tab("Richieste", richiestePanel);

        sezioni = new TabPane(
                new Tab("Aule", aulePanel),
                new Tab("Docenti", docentiPanel),
                new Tab("Prenotazioni", prenotazioniPanel),
                tabRichieste);
        sezioni.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        // Quando si apre una sezione la si ricarica: un'operazione fatta in un'altra
        // (cancellazione a cascata, approvazione di una richiesta) può averne cambiato i dati.
        sezioni.getSelectionModel().selectedItemProperty().addListener((osservato, prima, dopo) -> aggiornaSezione(dopo));
        setCenter(sezioni);
        setTop(creaBarraSuperiore());
    }

    private HBox creaBarraSuperiore() {
        Label titolo = new Label("ROOMLY");
        titolo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        etichettaRuolo.setStyle("-fx-text-fill: white;");
        Region spazio = new Region();
        HBox.setHgrow(spazio, Priority.ALWAYS);

        accedi.setOnAction(e -> login());
        cambiaPassword.setOnAction(e -> cambiaPassword());
        esci.setOnAction(e -> logout());

        HBox barra = new HBox(10, titolo, spazio, etichettaRuolo, accedi, cambiaPassword, esci);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(8, 12, 8, 12));
        barra.setStyle("-fx-background-color: #1b365d;");
        return barra;
    }

    /**
     * @brief Completa l'avvio (SD04): al primo avvio chiede i dati dell'Operatore,
     * poi mostra la vista Studente (RF09.a, RF09.d).
     */
    public void avvia() {
        // Il ruolo si applica subito: durante il primo avvio la finestra dietro mostra già la vista dello Studente
        aggiornaPerRuolo(Ruolo.STUDENTE);
        if (authController.onPrimoAvvio()) {
            creaOperatore();
        }
        aggiornaElenchi();
    }

    private void creaOperatore() {
        while (true) {
            Optional<List<String>> dati = chiediCampi("Primo avvio: crea l'account dell'Operatore",
                    List.of("E-mail", "Password", "Ripeti la password"), null);
            if (dati.isEmpty()) {
                Platform.exit();
                return;
            }
            List<String> v = dati.get();
            if (!v.get(1).equals(v.get(2))) {
                mostraErrore("Le due password non coincidono.");
            } else if (esegui(() -> authController.onCreaOperatore(v.get(0), v.get(1)))) {
                return;
            }
        }
    }

    private void login() {
        chiediCampi("Accedi", List.of("E-mail", "Password"), null).ifPresent(v -> {
            Ruolo[] ruolo = new Ruolo[1];
            if (esegui(() -> ruolo[0] = authController.onLogin(v.get(0), v.get(1)))) {
                aggiornaPerRuolo(ruolo[0]);
                aggiornaElenchi();
            }
        });
    }

    private void logout() {
        if (esegui(authController::onLogout)) {
            aggiornaPerRuolo(Ruolo.STUDENTE);
            aggiornaElenchi();
        }
    }

    private void cambiaPassword() {
        chiediCampi("Cambia password", List.of("Password attuale", "Nuova password", "Ripeti la nuova password"), null)
                .ifPresent(v -> {
                    if (!v.get(1).equals(v.get(2))) {
                        mostraErrore("Le due password nuove non coincidono.");
                    } else if (esegui(() -> authController.onCambiaPassword(v.get(0), v.get(1)))) {
                        mostraInfo("Password cambiata.");
                    }
                });
    }

    /**
     * @brief Mostra solo i comandi permessi al ruolo indicato (tabella 7.1 del design).
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        boolean ospite = ruolo == Ruolo.STUDENTE;
        etichettaRuolo.setText("Ruolo: " + nomeRuolo(ruolo));
        mostra(accedi, ospite);
        mostra(cambiaPassword, !ospite);
        mostra(esci, !ospite);

        if (ospite) {
            sezioni.getTabs().remove(tabRichieste);
        } else if (!sezioni.getTabs().contains(tabRichieste)) {
            sezioni.getTabs().add(tabRichieste);
        }
        aulePanel.aggiornaPerRuolo(ruolo);
        docentiPanel.aggiornaPerRuolo(ruolo);
        prenotazioniPanel.aggiornaPerRuolo(ruolo);
        richiestePanel.aggiornaPerRuolo(ruolo);
    }

    private void aggiornaElenchi() {
        aulePanel.aggiornaElenco();
        docentiPanel.aggiornaElenco();
        prenotazioniPanel.aggiornaElenco();
        if (sezioni.getTabs().contains(tabRichieste)) {
            richiestePanel.aggiornaElenco();
        }
    }

    
    /** Ricarica la sezione appena aperta. */
    private void aggiornaSezione(Tab sezione) {
        if (sezione == null) {
            return;
        }
        if (sezione.getContent() == aulePanel) {
            aulePanel.aggiornaElenco();
        } else if (sezione.getContent() == docentiPanel) {
            docentiPanel.aggiornaElenco();
        } else if (sezione.getContent() == prenotazioniPanel) {
            prenotazioniPanel.aggiornaElenco();
        } else if (sezione.getContent() == richiestePanel) {
            richiestePanel.aggiornaElenco();
        }
    }
    
    /**
     * @brief Mostra un messaggio di errore che indica il campo errato o il problema (RNF01).
     * @param messaggio testo dell'errore
     */
    public static void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio, ButtonType.OK);
        alert.setTitle("ROOMLY");
        alert.setHeaderText("Operazione non riuscita");
        alert.showAndWait();
    }

    /**
     * @brief Elenca ogni data in conflitto con il motivo (RF06.c, RNF01).
     * @param eccezione eccezione con l'elenco dei conflitti
     */
    public static void mostraConflitti(ConflittoPrenotazioneException eccezione) {
        StringBuilder testo = new StringBuilder();
        for (ConflittoPrenotazione c : eccezione.getConflitti()) {
            testo.append(c.getData().format(FORMATO_DATA)).append(": ").append(c.getMotivo()).append('\n');
        }
        Alert alert = new Alert(Alert.AlertType.WARNING, testo.toString(), ButtonType.OK);
        alert.setTitle("ROOMLY");
        alert.setHeaderText("Operazione non eseguita: ci sono date in conflitto");
        alert.showAndWait();
    }

    /**
     * @brief Chiede conferma prima di un'operazione distruttiva (RNF01).
     * @param messaggio testo della domanda
     * @return true se l'utente conferma
     */
    public static boolean chiediConferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, messaggio, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("ROOMLY");
        alert.setHeaderText("Conferma");
        return alert.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    // ------------------------------------------------------------------
    // Strumenti comuni alle sezioni (visibili solo nel package view)
    // ------------------------------------------------------------------

    /** Operazione di un controller che non restituisce nulla. */
    @FunctionalInterface
    interface Azione {
        void esegui() throws RoomlyException;
    }

    /** Operazione di un controller che restituisce un valore. */
    @FunctionalInterface
    interface Lettura<T> {
        T leggi() throws RoomlyException;
    }

    /** Esegue un'azione e mostra l'eventuale errore; restituisce true se è andata a buon fine. */
    static boolean esegui(Azione azione) {
        try {
            azione.esegui();
            return true;
        } catch (ConflittoPrenotazioneException e) {
            mostraConflitti(e);
        } catch (RoomlyException e) {
            mostraErrore(e.getMessage());
        } catch (RuntimeException e) {
            // Errore imprevisto che si mostra senza chiudere l'applicazione (design 7.3)
            mostraErrore("Errore imprevisto: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
        return false;
    }

    /** Legge un valore dal controller; in caso di errore lo mostra e restituisce un Optional vuoto. */
    static <T> Optional<T> leggi(Lettura<T> lettura) {
        Object[] risultato = new Object[1];
        boolean ok = esegui(() -> risultato[0] = lettura.leggi());
        @SuppressWarnings("unchecked")
        T valore = (T) risultato[0];
        return ok ? Optional.ofNullable(valore) : Optional.empty();
    }

    /** Azione di un controller che usa i testi inseriti in una finestra di campi. */
    @FunctionalInterface
    interface AzioneSuCampi {
        void esegui(List<String> valori) throws RoomlyException;
    }

    /**
     * Chiede i campi ed esegue l'azione. Se l'azione non riesce mostra l'errore e ripropone la finestra
     * con i testi già scritti (le password vanno riscritte), finché riesce o l'utente annulla.
     * Restituisce true se l'azione è riuscita.
     */
    static boolean compila(String titolo, List<String> etichette, List<String> valori, AzioneSuCampi azione) {
        List<String> correnti = valori;
        while (true) {
            Optional<List<String>> inseriti = chiediCampi(titolo, etichette, correnti);
            if (inseriti.isEmpty()) {
                return false;
            }
            List<String> v = inseriti.get();
            if (esegui(() -> azione.esegui(v))) {
                return true;
            }
            correnti = v;
        }
    }

    /**
     * Mostra una finestra con un campo per ogni etichetta e restituisce i testi inseriti.
     * Le etichette che contengono «password» diventano campi nascosti, «Tipo di attività»
     * diventa un elenco a tendina; le etichette che iniziano con «Data» o «Ora» mostrano il formato.
     */
    static Optional<List<String>> chiediCampi(String titolo, List<String> etichette, List<String> valori) {
        Dialog<List<String>> dialogo = new Dialog<>();
        dialogo.setTitle("ROOMLY");
        dialogo.setHeaderText(titolo);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(8);
        griglia.setPadding(new Insets(10));
        List<Supplier<String>> letture = new ArrayList<>();
        for (int i = 0; i < etichette.size(); i++) {
            String etichetta = etichette.get(i);
            String iniziale = (valori != null && i < valori.size() && valori.get(i) != null) ? valori.get(i) : "";
            String minuscola = etichetta.toLowerCase();
            if (etichetta.equals("Tipo di attività")) {
                ComboBox<TipoAttivita> tipo = new ComboBox<>();
                tipo.getItems().setAll(TipoAttivita.values());
                tipo.setValue(iniziale.isEmpty() ? TipoAttivita.LEZIONE : TipoAttivita.valueOf(iniziale));
                griglia.addRow(i, new Label(etichetta), tipo);
                letture.add(() -> tipo.getValue().name());
            } else {
                TextField campo = minuscola.contains("password") ? new PasswordField() : new TextField(iniziale);
                if (minuscola.startsWith("data")) {
                    campo.setPromptText("gg/mm/aaaa");
                } else if (minuscola.startsWith("ora")) {
                    campo.setPromptText("hh:mm");
                }
                campo.setPrefColumnCount(22);
                griglia.addRow(i, new Label(etichetta), campo);
                letture.add(campo::getText);
            }
        }
        dialogo.getDialogPane().setContent(griglia);
        dialogo.setResultConverter(b -> {
            if (b != ButtonType.OK) {
                return null;
            }
            List<String> risultato = new ArrayList<>();
            for (Supplier<String> lettura : letture) {
                risultato.add(lettura.get());
            }
            return risultato;
        });
        return dialogo.showAndWait();
    }

    /** Crea una colonna di tabella che mostra come testo il valore restituito dalla funzione. */
    static <T> TableColumn<T, String> colonna(String titolo, Function<T, Object> valore) {
        TableColumn<T, String> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(c -> new ReadOnlyStringWrapper(Objects.toString(valore.apply(c.getValue()), "")));
        return colonna;
    }

    /** Testo di avviso sugli effetti a cascata di una cancellazione (sezione 7.3 del design). */
    static String avvisoImpatti(RiepilogoImpatti impatti) {
        if (impatti == null || !impatti.hasImpatti()) {
            return "";
        }
        return "\n\nAttenzione: prenotazioni future da cancellare: " + impatti.getPrenotazioniCoinvolte()
                + "; richieste in attesa da rifiutare: " + impatti.getRichiesteCoinvolte() + ".";
    }

    /** Mostra o nasconde un elemento senza lasciare spazio vuoto. */
    static void mostra(javafx.scene.Node nodo, boolean visibile) {
        nodo.setVisible(visibile);
        nodo.setManaged(visibile);
    }

    static void mostraInfo(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, messaggio, ButtonType.OK);
        alert.setTitle("ROOMLY");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private static String nomeRuolo(Ruolo ruolo) {
        switch (ruolo) {
            case DOCENTE:
                return "Docente";
            case OPERATORE:
                return "Operatore";
            default:
                return "Studente";
        }
    }
}