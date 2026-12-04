package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.AuthController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;

/**
 * @brief Finestra principale di ROOMLY (sezione 7 del design).
 *
 * Contiene una barra superiore con il ruolo corrente e i comandi di accesso
 * (RNF01) e quattro sezioni: Aule, Docenti, Prenotazioni e Richieste.
 * A ogni login o logout mostra solo i comandi permessi al ruolo; i permessi
 * sono comunque verificati da SistemaRoomly (RNF02).
 */
public class MainFrame extends BorderPane {

    private final AuthController authController;
    private final AulePanel aulePanel;
    private final DocentiPanel docentiPanel;
    private final PrenotazioniPanel prenotazioniPanel;
    private final RichiestePanel richiestePanel;
    private final Tab tabRichieste;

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

        TabPane sezioni = new TabPane(
                new Tab("Aule", aulePanel),
                new Tab("Docenti", docentiPanel),
                new Tab("Prenotazioni", prenotazioniPanel),
                tabRichieste);
        sezioni.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        setCenter(sezioni);
        // TODO barra superiore: ruolo corrente, Accedi / Cambia password / Esci
    }

    /**
     * @brief Completa l'avvio (SD04): al primo avvio chiede i dati dell'Operatore,
     * poi mostra la vista Studente (RF09.a, RF09.d).
     */
    public void avvia() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra solo i comandi permessi al ruolo indicato (tabella 7.1 del design).
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore che indica il campo errato o il problema (RNF01).
     * @param messaggio testo dell'errore
     */
    public static void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elenca ogni data in conflitto con il motivo (RF06.c, RNF01).
     * @param eccezione eccezione con l'elenco dei conflitti
     */
    public static void mostraConflitti(ConflittoPrenotazioneException eccezione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede conferma prima di un'operazione distruttiva (RNF01).
     * @param messaggio testo della domanda
     * @return true se l'utente conferma
     */
    public static boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}