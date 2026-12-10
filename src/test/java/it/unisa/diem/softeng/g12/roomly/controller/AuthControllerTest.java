package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.EsportatoreCSV;
import it.unisa.diem.softeng.g12.roomly.persistence.FileArchivioRepository;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per AuthController (RF09).
 */
public class AuthControllerTest {

    @TempDir
    Path tempDir;

    private AuthController authController;

    @BeforeEach
    void setUp() throws Exception {
        SistemaRoomly sistema = new SistemaRoomly(
                new FileArchivioRepository(tempDir.resolve("archivio.dat")),
                new EsportatoreCSV(),
                new Sha256PasswordHasher());
        sistema.avvia();
        authController = new AuthController(sistema);
    }

    @Test
    void testCicloCompletoPrimoAvvioLoginCambioPasswordELogout() throws Exception {
        assertTrue(authController.onPrimoAvvio());
        assertEquals(Ruolo.STUDENTE, authController.getRuoloCorrente());

        authController.onCreaOperatore("admin@unisa.it", "Admin123!");
        assertFalse(authController.onPrimoAvvio());
        assertEquals(Ruolo.STUDENTE, authController.getRuoloCorrente());

        assertEquals(Ruolo.OPERATORE, authController.onLogin("admin@unisa.it", "Admin123!"));
        assertEquals(Ruolo.OPERATORE, authController.getRuoloCorrente());

        authController.onCambiaPassword("Admin123!", "NuovaPass456!");
        authController.onLogout();
        assertEquals(Ruolo.STUDENTE, authController.getRuoloCorrente());

        assertThrows(AutorizzazioneException.class,
                () -> authController.onLogin("admin@unisa.it", "Admin123!"));
        assertEquals(Ruolo.OPERATORE, authController.onLogin("admin@unisa.it", "NuovaPass456!"));
    }

    @Test
    void testLoginErratoPropagaAutorizzazioneException() throws Exception {
        authController.onCreaOperatore("admin@unisa.it", "Admin123!");
        assertThrows(AutorizzazioneException.class,
                () -> authController.onLogin("admin@unisa.it", "Sbagliata"));
    }
}