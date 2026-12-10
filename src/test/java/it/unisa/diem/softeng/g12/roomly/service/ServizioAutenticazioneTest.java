package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.Operatore;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.Utente;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per ServizioAutenticazione (RF09, RNF02).
 */
class ServizioAutenticazioneTest {

    private ArchivioDati archivio;
    private PasswordHasher hasher;
    private ServizioAutenticazione auth;

    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        hasher = new Sha256PasswordHasher();
        auth = new ServizioAutenticazione(archivio, hasher);
    }

    @Test
    void testStatoInizialeOspiteStudente() {
        assertFalse(auth.esisteOperatore());
        assertNull(auth.getUtenteCorrente());
        assertEquals(Ruolo.STUDENTE, auth.getRuoloCorrente());
    }

    @Test
    void testCreaOperatoreInizialeValido() throws ValidazioneException, AutorizzazioneException {
        auth.creaOperatoreIniziale("  Admin@Unisa.IT ", "AdminPass1!");

        assertTrue(auth.esisteOperatore());
        assertNotNull(archivio.getOperatore());
        assertEquals("admin@unisa.it", archivio.getOperatore().getEmail());
        assertNotEquals("AdminPass1!", archivio.getOperatore().getPasswordHash());
        assertTrue(hasher.verifica("AdminPass1!", archivio.getOperatore().getPasswordHash()));
        // Al primo avvio, dopo la creazione dell'Operatore, la sessione resta in vista Studente (RF09.a)
        assertEquals(Ruolo.STUDENTE, auth.getRuoloCorrente());
    }

    @Test
    void testCreaOperatoreDuplicatoLanciaAutorizzazioneException()
            throws ValidazioneException, AutorizzazioneException {
        auth.creaOperatoreIniziale("admin@unisa.it", "AdminPass1!");

        assertThrows(AutorizzazioneException.class,
                () -> auth.creaOperatoreIniziale("altro@unisa.it", "AltraPass1!"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "senza-chiocciola.it", "nome@dominio", "@unisa.it"})
    void testCreaOperatoreConEmailNonValidaLanciaValidazioneException(String emailNonValida) {
        assertThrows(ValidazioneException.class,
                () -> auth.creaOperatoreIniziale(emailNonValida, "AdminPass1!"));
    }

    @Test
    void testCreaOperatoreConEmailOPasswordNullaOVuotaLanciaValidazioneException() {
        assertThrows(ValidazioneException.class, () -> auth.creaOperatoreIniziale(null, "AdminPass1!"));
        assertThrows(ValidazioneException.class, () -> auth.creaOperatoreIniziale("admin@unisa.it", null));
        assertThrows(ValidazioneException.class, () -> auth.creaOperatoreIniziale("admin@unisa.it", "   "));
    }

    @Test
    void testLoginELogoutOperatore() throws ValidazioneException, AutorizzazioneException {
        auth.creaOperatoreIniziale("admin@unisa.it", "AdminPass1!");

        Utente loggato = auth.login("  ADMIN@unisa.it ", "AdminPass1!");

        assertInstanceOf(Operatore.class, loggato);
        assertEquals(Ruolo.OPERATORE, auth.getRuoloCorrente());
        assertSame(loggato, auth.getUtenteCorrente());

        auth.logout();

        assertNull(auth.getUtenteCorrente());
        assertEquals(Ruolo.STUDENTE, auth.getRuoloCorrente());
    }

    @Test
    void testLoginDocente() throws AutorizzazioneException {
        Docente docente = new Docente("D001", "gverdi@unisa.it", "Giuseppe", "Verdi", hasher.hash("DocPass1!"));
        archivio.getDocenti().put(docente.getCodiceIdentificativo(), docente);

        Utente loggato = auth.login("GVerdi@unisa.it", "DocPass1!");

        assertSame(docente, loggato);
        assertEquals(Ruolo.DOCENTE, auth.getRuoloCorrente());
    }

    @Test
    void testLoginConCredenzialiErrateONulleLanciaAutorizzazioneException()
            throws ValidazioneException, AutorizzazioneException {
        auth.creaOperatoreIniziale("admin@unisa.it", "AdminPass1!");
        Docente docente = new Docente("D001", "gverdi@unisa.it", "Giuseppe", "Verdi", hasher.hash("DocPass1!"));
        archivio.getDocenti().put("D001", docente);

        assertThrows(AutorizzazioneException.class, () -> auth.login("admin@unisa.it", "Sbagliata"));
        assertThrows(AutorizzazioneException.class, () -> auth.login("gverdi@unisa.it", "Sbagliata"));
        assertThrows(AutorizzazioneException.class, () -> auth.login("inesistente@unisa.it", "AdminPass1!"));
        assertThrows(AutorizzazioneException.class, () -> auth.login(null, "AdminPass1!"));
        assertThrows(AutorizzazioneException.class, () -> auth.login("admin@unisa.it", null));
        assertEquals(Ruolo.STUDENTE, auth.getRuoloCorrente());
    }

    @Test
    void testCambiaPasswordSuccessoPerOperatoreEDocente() throws ValidazioneException, AutorizzazioneException {
        auth.creaOperatoreIniziale("admin@unisa.it", "VecchiaPass1!");
        auth.login("admin@unisa.it", "VecchiaPass1!");

        auth.cambiaPassword("VecchiaPass1!", "NuovaPass2!");
        auth.logout();

        assertThrows(AutorizzazioneException.class, () -> auth.login("admin@unisa.it", "VecchiaPass1!"));
        assertEquals(Ruolo.OPERATORE, auth.login("admin@unisa.it", "NuovaPass2!").getRuolo());
        auth.logout();

        // Cambio password riuscito anche per il Docente
        Docente docente = new Docente("D001", "gverdi@unisa.it", "Giuseppe", "Verdi", hasher.hash("Provv1!"));
        archivio.getDocenti().put("D001", docente);
        auth.login("gverdi@unisa.it", "Provv1!");

        auth.cambiaPassword("Provv1!", "NuovaDoc2!");
        auth.logout();

        assertThrows(AutorizzazioneException.class, () -> auth.login("gverdi@unisa.it", "Provv1!"));
        assertSame(docente, auth.login("gverdi@unisa.it", "NuovaDoc2!"));
    }

    @Test
    void testCambiaPasswordErroriAutorizzazioneEValidazione() throws AutorizzazioneException {
        // Senza login
        assertThrows(AutorizzazioneException.class, () -> auth.cambiaPassword("qualsiasi", "Nuova1!"));

        Docente docente = new Docente("D001", "gverdi@unisa.it", "Giuseppe", "Verdi", hasher.hash("DocPass1!"));
        archivio.getDocenti().put("D001", docente);
        auth.login("gverdi@unisa.it", "DocPass1!");

        // Password attuale errata o null
        assertThrows(AutorizzazioneException.class, () -> auth.cambiaPassword("Errata!", "Nuova1!"));
        assertThrows(AutorizzazioneException.class, () -> auth.cambiaPassword(null, "Nuova1!"));

        // Nuova password vuota o null
        assertThrows(ValidazioneException.class, () -> auth.cambiaPassword("DocPass1!", ""));
        assertThrows(ValidazioneException.class, () -> auth.cambiaPassword("DocPass1!", "   "));
        assertThrows(ValidazioneException.class, () -> auth.cambiaPassword("DocPass1!", null));
    }

    @Test
    void testRichiediRuoloERichiediDocenteCorrente() throws ValidazioneException, AutorizzazioneException {
        // Stato iniziale STUDENTE
        assertDoesNotThrow(() -> auth.richiediRuolo(Ruolo.STUDENTE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediRuolo(Ruolo.DOCENTE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediRuolo(Ruolo.OPERATORE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediDocenteCorrente());

        // Login OPERATORE
        auth.creaOperatoreIniziale("admin@unisa.it", "AdminPass1!");
        auth.login("admin@unisa.it", "AdminPass1!");
        assertDoesNotThrow(() -> auth.richiediRuolo(Ruolo.OPERATORE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediRuolo(Ruolo.STUDENTE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediRuolo(Ruolo.DOCENTE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediDocenteCorrente());
        auth.logout();

        // Login DOCENTE
        Docente docente = new Docente("D001", "gverdi@unisa.it", "Giuseppe", "Verdi", hasher.hash("DocPass1!"));
        archivio.getDocenti().put("D001", docente);
        auth.login("gverdi@unisa.it", "DocPass1!");
        assertDoesNotThrow(() -> auth.richiediRuolo(Ruolo.DOCENTE));
        assertSame(docente, auth.richiediDocenteCorrente());
        assertThrows(AutorizzazioneException.class, () -> auth.richiediRuolo(Ruolo.STUDENTE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediRuolo(Ruolo.OPERATORE));
        auth.logout();

        // Verifica che dopo il logout del Docente si torni effettivamente a STUDENTE
        assertDoesNotThrow(() -> auth.richiediRuolo(Ruolo.STUDENTE));
        assertThrows(AutorizzazioneException.class, () -> auth.richiediDocenteCorrente());
    }
}