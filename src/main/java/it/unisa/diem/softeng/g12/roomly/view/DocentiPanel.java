package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * @brief Sezione Docenti: elenco ordinato e ricerca; per l'Operatore inserimento
 * con password provvisoria, modifica e cancellazione (RF01, RF02).
 */
public class DocentiPanel extends BorderPane {

    private final AnagraficheController anagraficheController;

    /**
     * @brief Crea la sezione.
     * @param anagraficheController controller di docenti e aule
     */
    public DocentiPanel(AnagraficheController anagraficheController) {
        this.anagraficheController = anagraficheController;
        setCenter(new Label("DocentiPanel: da completare"));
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