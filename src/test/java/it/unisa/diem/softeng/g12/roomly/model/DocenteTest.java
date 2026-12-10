package it.unisa.diem.softeng.g12.roomly.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per Docente, Operatore e metodi ereditati da Utente (RF01, RF02, RF09).
 */
class DocenteTest {

    @Test
    void testMetodiEreditatiDaUtenteERuoli() {
        Docente docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash1");
        Operatore operatore = new Operatore("admin@unisa.it", "hashOp");

        assertEquals(Ruolo.DOCENTE, docente.getRuolo());
        assertEquals(Ruolo.OPERATORE, operatore.getRuolo());

        // Verifica getter/setter ereditati dalla classe astratta Utente
        docente.setEmail("mario.rossi@unisa.it");
        docente.setPasswordHash("hash2");
        docente.setNome("Mario Luigi");
        docente.setCognome("Bianchi");

        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("hash2", docente.getPasswordHash());
        assertEquals("Mario Luigi", docente.getNome());
        assertEquals("Bianchi", docente.getCognome());
        assertEquals("admin@unisa.it", operatore.getEmail());
    }

    @Test
    void testCompareToOrdinaPerCognomeNomeECodiceCaseInsensitive() {
        Docente bianchi = new Docente("D003", "a@unisa.it", "Anna", "Bianchi", "h");
        Docente rossiAnna = new Docente("D002", "b@unisa.it", "anna", "rossi", "h");
        Docente rossiMario1 = new Docente("D001", "c@unisa.it", "Mario", "Rossi", "h");
        Docente rossiMario2 = new Docente("D005", "d@unisa.it", "Mario", "Rossi", "h");

        // Ramo 1: cognome diverso
        assertTrue(bianchi.compareTo(rossiAnna) < 0);
        assertTrue(rossiAnna.compareTo(bianchi) > 0);

        // Ramo 2: stesso cognome (case-insensitive), nome diverso
        assertTrue(rossiAnna.compareTo(rossiMario1) < 0);
        assertTrue(rossiMario1.compareTo(rossiAnna) > 0);

        // Ramo 3: omonimi -> spareggio su codiceIdentificativo
        assertTrue(rossiMario1.compareTo(rossiMario2) < 0);
        assertEquals(0, rossiMario1.compareTo(new Docente("d001", "x@unisa.it", "Mario", "Rossi", "h")));
    }

    @Test
    void testEqualsHashCodeEToString() {
        Docente d1 = new Docente("D001", "a@unisa.it", "Mario", "Rossi", "h1");
        Docente d1Copia = new Docente("D001", "altro@unisa.it", "Altro", "Nome", "h2");
        Docente d2 = new Docente("D002", "a@unisa.it", "Mario", "Rossi", "h1");

        assertEquals(d1, d1);
        assertEquals(d1, d1Copia);
        assertEquals(d1.hashCode(), d1Copia.hashCode());
        assertNotEquals(d1, d2);
        assertNotEquals(d1, null);
        assertNotEquals(d1, "D001");
        assertTrue(d1.toString().contains("Rossi"));
    }
}