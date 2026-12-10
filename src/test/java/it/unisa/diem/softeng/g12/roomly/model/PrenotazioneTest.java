package it.unisa.diem.softeng.g12.roomly.model;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per Prenotazione (RF05, RF07, RF12).
 */
class PrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private FasciaOraria fascia09_11;
    private FasciaOraria fascia11_13;
    private LocalDate data;

    @BeforeEach
    void setUp() throws ValidazioneException {
        aula = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash");
        fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        fascia11_13 = new FasciaOraria(LocalTime.of(11, 0), LocalTime.of(13, 0));
        data = LocalDate.of(2026, 6, 10);
    }

    @Test
    void testIsRicorrenteClassiDiEquivalenzaIdSerie() {
        Prenotazione singolaNull = new Prenotazione("P1", null, aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);
        Prenotazione singolaBlank = new Prenotazione("P2", "   ", aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);
        Prenotazione ricorrente = new Prenotazione("P3", "SERIE-1", aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);

        assertFalse(singolaNull.isRicorrente());
        assertFalse(singolaBlank.isRicorrente());
        assertTrue(ricorrente.isRicorrente());
    }

    @Test
    void testIsFuturaRispettoAValoriLimite() {
        Prenotazione p = new Prenotazione("P1", null, aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);

        // Inizio prenotazione: 2026-06-10 09:00
        assertTrue(p.isFuturaRispettoA(LocalDateTime.of(2026, 6, 10, 8, 59)));  // 1 minuto prima -> futura
        assertFalse(p.isFuturaRispettoA(LocalDateTime.of(2026, 6, 10, 9, 0)));  // istante esatto -> NON strettamente futura
        assertFalse(p.isFuturaRispettoA(LocalDateTime.of(2026, 6, 10, 9, 1)));  // 1 minuto dopo -> passata
        assertFalse(p.isFuturaRispettoA(null));                                 // input nullo -> false
    }

    @Test
    void testIsFuturaConCampiNulliESetter() throws ValidazioneException {
        LocalDateTime adesso = LocalDateTime.of(2026, 6, 10, 8, 0);

        // Rami difensivi: data == null oppure fasciaOraria == null -> false senza NullPointerException
        Prenotazione senzaData = new Prenotazione("P-ND", null, aula, docente, TipoAttivita.LEZIONE, "X", null, fascia09_11);
        Prenotazione senzaFascia = new Prenotazione("P-NF", null, aula, docente, TipoAttivita.LEZIONE, "X", data, null);
        assertFalse(senzaData.isFuturaRispettoA(adesso));
        assertFalse(senzaFascia.isFuturaRispettoA(adesso));

        // Verifica di tutti i setter
        Prenotazione p = new Prenotazione("P1", null, aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);
        Aula aula2 = new Aula("F02", "Aula F2", "Edificio F", "Primo", 80, "");
        Docente docente2 = new Docente("D002", "lbianchi@unisa.it", "Luca", "Bianchi", "h2");
        LocalDate nuovaData = data.plusDays(2);

        p.setAula(aula2);
        p.setDocente(docente2);
        p.setTipoAttivita(TipoAttivita.ESAME);
        p.setDenominazione("Appello");
        p.setData(nuovaData);
        p.setFasciaOraria(fascia11_13);

        assertEquals(aula2, p.getAula());
        assertEquals(docente2, p.getDocente());
        assertEquals(TipoAttivita.ESAME, p.getTipoAttivita());
        assertEquals("Appello", p.getDenominazione());
        assertEquals(nuovaData, p.getData());
        assertEquals(fascia11_13, p.getFasciaOraria());
    }

    @Test
    void testCompareToOrdinaPerDataFasciaEId() {
        Prenotazione p1 = new Prenotazione("P1", null, aula, docente, TipoAttivita.LEZIONE, "A", data, fascia09_11);
        Prenotazione p2 = new Prenotazione("P2", null, aula, docente, TipoAttivita.LEZIONE, "B", data, fascia09_11);
        Prenotazione pDopoFascia = new Prenotazione("P0", null, aula, docente, TipoAttivita.LEZIONE, "C", data, fascia11_13);
        Prenotazione pDopoGiorno = new Prenotazione("P0", null, aula, docente, TipoAttivita.LEZIONE, "D", data.plusDays(1), fascia09_11);

        // Ramo 1: data diversa
        assertTrue(p1.compareTo(pDopoGiorno) < 0);
        // Ramo 2: stessa data, fascia diversa
        assertTrue(p1.compareTo(pDopoFascia) < 0);
        // Ramo 3: stessa data e fascia -> spareggio per id
        assertTrue(p1.compareTo(p2) < 0);
        assertEquals(0, p1.compareTo(new Prenotazione("P1", null, aula, docente, TipoAttivita.ESAME, "X", data, fascia09_11)));
    }

    @Test
    void testEqualsHashCodeEToString() {
        Prenotazione p1 = new Prenotazione("P1", null, aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);
        Prenotazione p1Copia = new Prenotazione("P1", "S1", aula, docente, TipoAttivita.ESAME, "Altro", data.plusDays(1), fascia11_13);
        Prenotazione p2 = new Prenotazione("P2", null, aula, docente, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);

        assertEquals(p1, p1);
        assertEquals(p1, p1Copia);
        assertEquals(p1.hashCode(), p1Copia.hashCode());
        assertNotEquals(p1, p2);
        assertNotEquals(p1, null);
        assertNotEquals(p1, "P1");
        assertTrue(p1.toString().contains("F01"));
    }
}