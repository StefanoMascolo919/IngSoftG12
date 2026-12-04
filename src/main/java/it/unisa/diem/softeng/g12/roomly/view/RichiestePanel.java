package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * @brief Sezione Richieste: per il Docente le proprie richieste e l'invio di una
 * nuova richiesta; per l'Operatore le richieste in attesa con Approva e Rifiuta
 * (RF10, RF11). Non visibile allo Studente.
 */
public class RichiestePanel extends BorderPane {

    private final RichiesteController richiesteController;

    /**
     * @brief Crea la sezione.
     * @param richiesteController controller delle richieste
     */
    public RichiestePanel(RichiesteController richiesteController) {
        this.richiesteController = richiesteController;
        setCenter(new Label("RichiestePanel: da completare"));
    }

    /**
     * @brief Ricarica i dati mostrati chiedendoli al controller.
     */
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra o nasconde i comandi in base al ruolo corrente.
     * @param ruolo ruolo corrente
     */
    public void aggiornaPerRuolo(Ruolo ruolo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}