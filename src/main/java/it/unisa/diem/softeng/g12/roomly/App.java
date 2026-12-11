package it.unisa.diem.softeng.g12.roomly;

import it.unisa.diem.softeng.g12.roomly.controller.AnagraficheController;
import it.unisa.diem.softeng.g12.roomly.controller.AuthController;
import it.unisa.diem.softeng.g12.roomly.controller.PrenotazioniController;
import it.unisa.diem.softeng.g12.roomly.controller.RichiesteController;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatoreCSV;
import it.unisa.diem.softeng.g12.roomly.persistence.FileArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import it.unisa.diem.softeng.g12.roomly.view.MainFrame;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @brief Punto di avvio di ROOMLY (diagramma di sequenza SD04).
 *
 * È l'unica classe che conosce le implementazioni concrete di persistence:
 * le crea e le passa a SistemaRoomly, che le usa solo tramite le interfacce
 * (inversione delle dipendenze). Poi crea i controller e la finestra principale.
 */
public class App extends Application {

    /** Percorso del file dell'archivio (RF08). */
    private static final Path FILE_ARCHIVIO =
            Path.of(System.getProperty("user.home"), ".roomly", "archivio.dat");

    /**
     * @brief Avvia l'applicazione JavaFX.
     * @param stage finestra principale fornita da JavaFX
     * @throws Exception se JavaFX non riesce a creare la finestra
     */
    @Override
    public void start(Stage stage) throws Exception {
        SistemaRoomly sistema = new SistemaRoomly(
                new FileArchivioRepository(FILE_ARCHIVIO),
                new EsportatoreCSV(),
                new Sha256PasswordHasher());
        try {
            sistema.avvia();
        } catch (PersistenzaException e) {
            // Senza archivio non si parte: un archivio vuoto salvato sopra il file cancellerebbe i dati (RNF03)
            MainFrame.mostraErrore("Impossibile leggere l'archivio.\n" + e.getMessage()
                    + "\n\nIl file non è stato modificato. L'applicazione verrà chiusa.");
            Platform.exit();
            return;
        }

        MainFrame finestra = new MainFrame(
                new AuthController(sistema),
                new AnagraficheController(sistema),
                new PrenotazioniController(sistema),
                new RichiesteController(sistema));

        stage.setTitle("ROOMLY");
        stage.setScene(new Scene(finestra, 1100, 700));
        stage.show();
        finestra.avvia();
    }

    /**
     * @brief Metodo main: lancia l'applicazione JavaFX.
     * @param args argomenti da riga di comando (non usati)
     */
    public static void main(String[] args) {
        launch(args);
    }
}