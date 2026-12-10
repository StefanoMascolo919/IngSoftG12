package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.exception.DuplicatoException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestoreAuleTest {

    private ArchivioDati archivio;
    private GestoreAule gestore;
    private LocalDate oggi;

    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        gestore = new GestoreAule(archivio);
        oggi = LocalDate.of(2026, 5, 10);
    }

    @Test
    public void testInserisciETrovaPerCodice() throws Exception {
        Aula creata = gestore.inserisci("A01", "Aula Magna", "Edificio F", "Terra", 150, "Proiettore",
                StatoAula.DISPONIBILE, null, oggi);

        assertNotNull(creata);
        assertEquals("A01", creata.getCodiceIdentificativo());
        assertEquals(150, creata.getCapienza());
        assertEquals(StatoAula.DISPONIBILE, creata.getStato());
        assertEquals(creata, gestore.trovaPerCodice("A01"));
    }

    @Test
    public void testInserisciDuplicatoLanciaEccezione() throws Exception {
        gestore.inserisci("A01", "Aula Magna", "Edificio F", "Terra", 150, "",
                StatoAula.DISPONIBILE, null, oggi);

        assertThrows(DuplicatoException.class, () -> {
            gestore.inserisci("A01", "Altra Aula", "Edificio E", "Primo", 80, "",
                    StatoAula.DISPONIBILE, null, oggi);
        });
    }

    @Test
    public void testInserisciCampiNonValidiLanciaEccezione() {
        assertThrows(ValidazioneException.class, () -> {
            gestore.inserisci("", "Aula 1", "Edificio F", "Terra", 50, "",
                    StatoAula.DISPONIBILE, null, oggi);
        });
        assertThrows(ValidazioneException.class, () -> {
            gestore.inserisci("A02", "Aula 2", "Edificio F", "Terra", 0, "",
                    StatoAula.DISPONIBILE, null, oggi);
        });
        assertThrows(ValidazioneException.class, () -> {
            gestore.inserisci("A03", "Aula 3", "Edificio F", "Terra", 50, "",
                    StatoAula.NON_DISPONIBILE, oggi.minusDays(1), oggi);
        });
    }

    @Test
    public void testModificaERimuovi() throws Exception {
        gestore.inserisci("A01", "Aula 1", "Edificio F", "Terra", 50, "Vecchie note",
                StatoAula.DISPONIBILE, null, oggi);

        Aula modificata = gestore.modifica("A01", "Aula 1 Rinnovata", "Edificio F3", "Primo", 90, "LIM e Microfono");
        assertEquals("Aula 1 Rinnovata", modificata.getNome());
        assertEquals(90, modificata.getCapienza());
        assertEquals("LIM e Microfono", modificata.getNoteDotazioni());

        gestore.rimuovi("A01");
        assertThrows(ValidazioneException.class, () -> gestore.trovaPerCodice("A01"));
    }

    @Test
    public void testModificaERimuoviErroriValidazione() throws Exception {
        gestore.inserisci("A01", "Aula 1", "Edificio F", "Terra", 50, "", StatoAula.DISPONIBILE, null, oggi);

        // Stato o data corrente null in inserimento
        assertThrows(ValidazioneException.class, () ->
                gestore.inserisci("A02", "Aula 2", "Edificio F", "Terra", 50, "", null, null, oggi));
        assertThrows(ValidazioneException.class, () ->
                gestore.inserisci("A02", "Aula 2", "Edificio F", "Terra", 50, "", StatoAula.DISPONIBILE, null, null));

        // Modifica con campi non validi o aula inesistente
        assertThrows(ValidazioneException.class, () -> gestore.modifica("A01", "", "Edificio F", "Terra", 50, ""));
        assertThrows(ValidazioneException.class, () -> gestore.modifica("A01", "Aula 1", "Edificio F", "Terra", -10, ""));
        assertThrows(ValidazioneException.class, () -> gestore.modifica("INESISTENTE", "Aula X", "Edificio F", "Terra", 50, ""));
        assertThrows(ValidazioneException.class, () -> gestore.rimuovi("INESISTENTE"));
    }

    @Test
    public void testIndisponibilitaERipristinoAutomatico() throws Exception {
        gestore.inserisci("A01", "Aula 1", "Edificio F", "Terra", 50, "",
                StatoAula.DISPONIBILE, null, oggi);

        LocalDate dataRiapertura = oggi.plusDays(3);
        gestore.impostaIndisponibilita("A01", dataRiapertura, oggi);
        assertEquals(StatoAula.NON_DISPONIBILE, gestore.trovaPerCodice("A01").getStato());

        assertFalse(gestore.aggiornaStatoDisponibilita(oggi.plusDays(2)));
        assertEquals(StatoAula.NON_DISPONIBILE, gestore.trovaPerCodice("A01").getStato());

        assertTrue(gestore.aggiornaStatoDisponibilita(dataRiapertura));
        assertEquals(StatoAula.DISPONIBILE, gestore.trovaPerCodice("A01").getStato());
        assertNull(gestore.trovaPerCodice("A01").getDataRipristino());
    }

    @Test
    public void testIndisponibilitaErroriTempoIndeterminatoECercaCombinata() throws Exception {
        gestore.inserisci("F01", "Lab Info", "Edificio F", "Terra", 40, "", StatoAula.DISPONIBILE, null, oggi);
        gestore.inserisci("F02", "Lab Reti", "Edificio F", "Primo", 90, "", StatoAula.DISPONIBILE, null, oggi);

        // Data di ripristino nel passato o oggi null -> ValidazioneException
        assertThrows(ValidazioneException.class, () -> gestore.impostaIndisponibilita("F01", oggi.minusDays(1), oggi));
        assertThrows(ValidazioneException.class, () -> gestore.impostaIndisponibilita("F01", oggi.plusDays(2), null));

        // Indisponibilità a tempo indeterminato (null): non si ripristina automaticamente
        gestore.impostaIndisponibilita("F01", null, oggi);
        assertFalse(gestore.aggiornaStatoDisponibilita(oggi.plusYears(1)));
        assertFalse(gestore.aggiornaStatoDisponibilita(null));
        assertEquals(StatoAula.NON_DISPONIBILE, gestore.trovaPerCodice("F01").getStato());

        // Ricerca combinata: testo su codice ("f0") + capienza minima 50 -> solo F02
        List<Aula> combinate = gestore.cerca("f0", 50, oggi);
        assertEquals(1, combinate.size());
        assertEquals("F02", combinate.get(0).getCodiceIdentificativo());
    }

    @Test
    public void testRipristinoManuale() throws Exception {
        gestore.inserisci("A01", "Aula 1", "Edificio F", "Terra", 50, "",
                StatoAula.NON_DISPONIBILE, null, oggi);

        gestore.ripristinaDisponibilita("A01");
        assertEquals(StatoAula.DISPONIBILE, gestore.trovaPerCodice("A01").getStato());
    }

    @Test
    public void testElencaECerca() throws Exception {
        gestore.inserisci("F01", "Laboratorio Informatica", "Edificio F", "Terra", 40, "",
                StatoAula.DISPONIBILE, null, oggi);
        gestore.inserisci("P02", "Aula Magna", "Edificio P", "Terra", 200, "",
                StatoAula.DISPONIBILE, null, oggi);

        assertEquals(2, gestore.elenca(oggi).size());

        List<Aula> perTesto = gestore.cerca("lab", null, oggi);
        assertEquals(1, perTesto.size());
        assertEquals("F01", perTesto.get(0).getCodiceIdentificativo());

        List<Aula> perCapienza = gestore.cerca(null, 100, oggi);
        assertEquals(1, perCapienza.size());
        assertEquals("P02", perCapienza.get(0).getCodiceIdentificativo());
    }
}