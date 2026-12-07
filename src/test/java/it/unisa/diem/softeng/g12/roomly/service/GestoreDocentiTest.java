package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.exception.DuplicatoException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.Sha256PasswordHasher;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestoreDocentiTest {

    private ArchivioDati archivio;
    private GestoreDocenti gestore;

    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        gestore = new GestoreDocenti(archivio, new Sha256PasswordHasher());
    }

    @Test
    public void testInserisciETrovaPerCodice() throws Exception {
        Docente d = gestore.inserisci("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Temp1234!");

        assertNotNull(d);
        assertEquals("D001", d.getCodiceIdentificativo());
        assertEquals("mario.rossi@unisa.it", d.getEmail());
        assertEquals(d, gestore.trovaPerCodice("D001"));
    }

    @Test
    public void testInserisciDuplicatoLanciaEccezione() throws Exception {
        gestore.inserisci("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Temp1234!");

        assertThrows(DuplicatoException.class, () -> {
            gestore.inserisci("D001", "altro@unisa.it", "Luigi", "Verdi", "Temp1234!");
        });

        assertThrows(DuplicatoException.class, () -> {
            gestore.inserisci("D002", "mario.rossi@unisa.it", "Luigi", "Verdi", "Temp1234!");
        });
    }

    @Test
    public void testModificaERimuovi() throws Exception {
        gestore.inserisci("D001", "mario.rossi@unisa.it", "Mario", "Rossi", "Temp1234!");

        Docente aggiornato = gestore.modifica("D001", "m.rossi@unisa.it", "Mario Giuseppe", "Rossi");
        assertEquals("m.rossi@unisa.it", aggiornato.getEmail());
        assertEquals("Mario Giuseppe", aggiornato.getNome());

        gestore.rimuovi("D001");
        assertThrows(ValidazioneException.class, () -> gestore.trovaPerCodice("D001"));
    }

    @Test
    public void testElencaOrdinatiECerca() throws Exception {
        gestore.inserisci("D002", "g.verdi@unisa.it", "Giuseppe", "Verdi", "Temp1234!");
        gestore.inserisci("D001", "a.bianchi@unisa.it", "Anna", "Bianchi", "Temp1234!");
        gestore.inserisci("D003", "m.rossi@unisa.it", "Mario", "Rossi", "Temp1234!");

        List<Docente> ordinati = gestore.elencaOrdinati();
        assertEquals(3, ordinati.size());
        assertEquals("Bianchi", ordinati.get(0).getCognome());
        assertEquals("Rossi", ordinati.get(1).getCognome());
        assertEquals("Verdi", ordinati.get(2).getCognome());

        List<Docente> trovati = gestore.cerca("ros");
        assertEquals(1, trovati.size());
        assertEquals("D003", trovati.get(0).getCodiceIdentificativo());
    }
}