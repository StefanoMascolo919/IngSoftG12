package it.unisa.diem.softeng.g12.roomly.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per ArchivioDati (RF08).
 */
public class ArchivioDatiTest {

    @Test
    void testCostruttoreInizializzaArchivioVuotoSenzaOperatore() {
        ArchivioDati archivio = new ArchivioDati();

        assertNull(archivio.getOperatore());
        assertNotNull(archivio.getDocenti());
        assertTrue(archivio.getDocenti().isEmpty());
        assertNotNull(archivio.getAule());
        assertTrue(archivio.getAule().isEmpty());
        assertNotNull(archivio.getPrenotazioni());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertNotNull(archivio.getRichieste());
        assertTrue(archivio.getRichieste().isEmpty());
    }

    @Test
    void testSetOperatore() {
        ArchivioDati archivio = new ArchivioDati();
        Operatore operatore = new Operatore("admin@unisa.it", "hash");

        archivio.setOperatore(operatore);

        assertSame(operatore, archivio.getOperatore());
    }
}