package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * @brief Sezione Aule: elenco, ricerca, aule libere; per l'Operatore inserimento,
 * modifica, cancellazione, indisponibilità e ripristino (RF03, RF04, RF14).
 */
public class AulePanel extends BorderPane {

    private final AnagraficheController anagraficheController;
    private final PrenotazioniController prenotazioniController;

    /**
     * @brief Crea la sezione.
     * @param anagraficheController controller di docenti e aule
     * @param prenotazioniController controller usato per la ricerca delle aule libere
     */
    public AulePanel(AnagraficheController anagraficheController, PrenotazioniController prenotazioniController) {
        this.anagraficheController = anagraficheController;
        this.prenotazioniController = prenotazioniController;
        setCenter(new Label("AulePanel: da completare"));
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