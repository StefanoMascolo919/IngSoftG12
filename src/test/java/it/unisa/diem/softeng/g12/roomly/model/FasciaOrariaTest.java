package it.unisa.diem.softeng.g12.roomly.model;

import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per FasciaOraria (RF05.x.3, RF06).
 */

class FasciaOrariaTest {
      // FIXTURE: fascia di riferimento ricreata pulita prima di ogni test
    private FasciaOraria fascia09_11;

    @BeforeEach
    void setUp() throws ValidazioneException {
        fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
    }

    // --- 1. COSTRUTTORE: Classi di equivalenza valide + valore limite minimo ---
    @Test
    void testCostruttoreValidoEValoreLimiteMinimo() throws ValidazioneException {
        // Caso tipico (dalla fixture)
        assertEquals(LocalTime.of(9, 0), fascia09_11.getOraInizio());
        assertEquals(LocalTime.of(11, 0), fascia09_11.getOraFine());
        assertEquals("09:00 - 11:00", fascia09_11.toString());

        // Valore limite valido: durata di 1 solo minuto (confine subito dopo inizio == fine)
        FasciaOraria unMinuto = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(9, 1));
        assertEquals(LocalTime.of(9, 0), unMinuto.getOraInizio());
        assertEquals(LocalTime.of(9, 1), unMinuto.getOraFine());
    }

    // --- 2. COSTRUTTORE: Classi di equivalenza non valide + confine inizio == fine ---
    @Test
    void testCostruttoreInputNonValidiLanciaValidazioneException() {
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        // Classi non valide: parametri null
        assertThrows(ValidazioneException.class, () -> new FasciaOraria(null, undici));
        assertThrows(ValidazioneException.class, () -> new FasciaOraria(nove, null));
        assertThrows(ValidazioneException.class, () -> new FasciaOraria(null, null));

        // Valore limite non valido: oraInizio == oraFine
        assertThrows(ValidazioneException.class, () -> new FasciaOraria(nove, nove));

        // Classe non valida: oraInizio > oraFine (orari invertiti)
        assertThrows(ValidazioneException.class, () -> new FasciaOraria(undici, nove));
    }

    // --- 3. SOVRAPPONE: Boundary testing (consecutive vs 1 minuto) + tutti i casi ---
    @Test
    void testSovrapponeCasiNonSovrappostiEConsecutive() throws ValidazioneException {
        // Disgiunte (prima e dopo)
        FasciaOraria prima = new FasciaOraria(LocalTime.of(7, 0), LocalTime.of(8, 30));
        FasciaOraria dopo = new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertFalse(fascia09_11.sovrappone(prima));
        assertFalse(fascia09_11.sovrappone(dopo));

        // VALORE LIMITE CHIAVE (RF06): fasce consecutive (estremi coincidenti) -> NON si sovrappongono
        FasciaOraria consecutivaDopo = new FasciaOraria(LocalTime.of(11, 0), LocalTime.of(13, 0));
        FasciaOraria consecutivaPrima = new FasciaOraria(LocalTime.of(7, 0), LocalTime.of(9, 0));
        assertFalse(fascia09_11.sovrappone(consecutivaDopo));
        assertFalse(fascia09_11.sovrappone(consecutivaPrima));

        // White-box: ramo if (altra == null)
        assertFalse(fascia09_11.sovrappone(null));
    }

    @Test
    void testSovrapponeCasiSovrappostiEValoreLimiteUnMinuto() throws ValidazioneException {
        // Valore limite: sovrapposizione di 1 solo minuto (10:59-11:00 e 09:00-09:01)
        FasciaOraria limiteDestro = new FasciaOraria(LocalTime.of(10, 59), LocalTime.of(12, 0));
        FasciaOraria limiteSinistro = new FasciaOraria(LocalTime.of(8, 0), LocalTime.of(9, 1));
        assertTrue(fascia09_11.sovrappone(limiteDestro));
        assertTrue(fascia09_11.sovrappone(limiteSinistro));

        // Sovrapposizione parziale, identica e contenuta
        FasciaOraria parziale = new FasciaOraria(LocalTime.of(10, 0), LocalTime.of(12, 0));
        FasciaOraria identica = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria interna = new FasciaOraria(LocalTime.of(9, 30), LocalTime.of(10, 30));
        assertTrue(fascia09_11.sovrappone(parziale));
        assertTrue(fascia09_11.sovrappone(identica));
        assertTrue(fascia09_11.sovrappone(interna));
    }

    // --- 4. COMPARETO: Branch coverage (oraInizio diversa vs uguale) ---
    @Test
    void testCompareToOrdinaPerOraInizioEPoiPerOraFine() throws ValidazioneException {
        FasciaOraria uguale = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria iniziaDopo = new FasciaOraria(LocalTime.of(10, 0), LocalTime.of(11, 0));
        FasciaOraria stessaInizioFineDopo = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(12, 0));

        // Ramo 1: oraInizio diversa
        assertTrue(fascia09_11.compareTo(iniziaDopo) < 0);
        assertTrue(iniziaDopo.compareTo(fascia09_11) > 0);

        // Ramo 2 (spareggio): stessa oraInizio, oraFine diversa
        assertTrue(fascia09_11.compareTo(stessaInizioFineDopo) < 0);
        assertTrue(stessaInizioFineDopo.compareTo(fascia09_11) > 0);

        // Uguali -> 0
        assertEquals(0, fascia09_11.compareTo(uguale));
    }

    // --- 5. EQUALS E HASHCODE: Branch coverage su tutti gli if di equals ---
    @Test
    void testEqualsEHashCode() throws ValidazioneException {
        FasciaOraria stessaValori = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria inizioDiverso = new FasciaOraria(LocalTime.of(8, 0), LocalTime.of(11, 0));
        FasciaOraria fineDiversa = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(12, 0));

        // Ramo this == o
        assertEquals(fascia09_11, fascia09_11);
        // Valori uguali -> equals true e stesso hashCode
        assertEquals(fascia09_11, stessaValori);
        assertEquals(fascia09_11.hashCode(), stessaValori.hashCode());

        // Valori diversi
        assertNotEquals(fascia09_11, inizioDiverso);
        assertNotEquals(fascia09_11, fineDiversa);

        // Ramo !(o instanceof FasciaOraria): null e oggetto di altro tipo
        assertNotEquals(fascia09_11, null);
        assertNotEquals(fascia09_11, "09:00 - 11:00");
    }  
}
