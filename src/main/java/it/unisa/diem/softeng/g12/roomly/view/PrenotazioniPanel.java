package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * @brief Sezione Prenotazioni: elenco cronologico con filtri; per l'Operatore
 * inserimento singolo o ricorrente, modifica e cancellazione dell'occorrenza o della
 * serie futura ed esportazione CSV (RF05, RF07, RF12, RF13, RF15).
 */
public class PrenotazioniPanel extends BorderPane {

    private final PrenotazioniController prenotazioniController;
    private final AnagraficheController anagraficheController;

    /**
     * @brief Crea la sezione.
     * @param prenotazioniController controller delle prenotazioni
     * @param anagraficheController controller usato per proporre aule e docenti
     */
    public PrenotazioniPanel(PrenotazioniController prenotazioniController, AnagraficheController anagraficheController) {
        this.prenotazioniController = prenotazioniController;
        this.anagraficheController = anagraficheController;
        setCenter(new Label("PrenotazioniPanel: da completare"));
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