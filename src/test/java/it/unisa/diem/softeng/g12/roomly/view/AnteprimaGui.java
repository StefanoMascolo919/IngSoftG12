package it.unisa.diem.softeng.g12.roomly.view;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.AuthController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatoreCSV;
import it.unisa.diem.softeng.g12.roomly.persistence.FileArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Stage;

/**
 * Anteprima della GUI durante lo sviluppo (non fa parte del prodotto).
 * Apre MainFrame senza avviare SistemaRoomly e chiede quale ruolo simulare,
 * così si vedono i comandi di ogni ruolo anche se service e controller non sono finiti.
 * In NetBeans: tasto destro su questo file → Run File (Maiusc+F6).
 */
public class AnteprimaGui {

    public static void main(String[] args) {
        Application.launch(Finestra.class, args);
    }

    /** La classe JavaFX vera e propria: è separata dal main per evitare l'errore "JavaFX runtime components are missing". */
    public static class Finestra extends Application {
        @Override
        public void start(Stage stage) {
            SistemaRoomly sistema = new SistemaRoomly(
                    new FileArchivioRepository(Path.of(System.getProperty("java.io.tmpdir"), "roomly-anteprima.dat")),
                    new EsportatoreCSV(),
                    new Sha256PasswordHasher());
            MainFrame finestra = new MainFrame(
                    new AuthController(sistema),
                    new AnagraficheController(sistema),
                    new PrenotazioniController(sistema),
                    new RichiesteController(sistema));

            ChoiceDialog<Ruolo> scelta = new ChoiceDialog<>(Ruolo.OPERATORE, Ruolo.values());
            scelta.setHeaderText("Quale ruolo vuoi vedere?");
            Ruolo ruolo = scelta.showAndWait().orElse(Ruolo.STUDENTE);

            stage.setTitle("ROOMLY – anteprima (" + ruolo + ")");
            stage.setScene(new Scene(finestra, 1100, 700));
            stage.show();
            finestra.aggiornaPerRuolo(ruolo);
        }
    }
}