package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestorePrenotazioniTest {

    private ArchivioDati archivio;
    private GestorePrenotazioni gestore;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private LocalDateTime adesso;
    private FasciaOraria fascia09_11;
    private FasciaOraria fascia11_13;

    @BeforeEach
    public void setUp() throws Exception {
        archivio = new ArchivioDati();
        gestore = new GestorePrenotazioni(archivio, new VerificatoreSovrapposizioni());

        aula1 = new Aula("F01", "Aula F1", "Edificio F", "Terra", 120, "");
        aula2 = new Aula("F02", "Aula F2", "Edificio F", "Primo", 60, "");
        archivio.getAule().put(aula1.getCodiceIdentificativo(), aula1);
        archivio.getAule().put(aula2.getCodiceIdentificativo(), aula2);

        docente1 = new Docente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "hash1");
        docente2 = new Docente("D002", "l.bianchi@unisa.it", "Luigi", "Bianchi", "hash2");
        archivio.getDocenti().put(docente1.getCodiceIdentificativo(), docente1);
        archivio.getDocenti().put(docente2.getCodiceIdentificativo(), docente2);

        adesso = LocalDateTime.of(2026, 6, 1, 8, 0);
        fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        fascia11_13 = new FasciaOraria(LocalTime.of(11, 0), LocalTime.of(13, 0));
    }

    @Test
    public void testInserisciSingolaValidaEConflitto() throws Exception {
        LocalDate data = LocalDate.of(2026, 6, 10);
        Prenotazione p = gestore.inserisciSingola(
                aula1, docente1, TipoAttivita.LEZIONE, "Ingegneria del Software", data, fascia09_11, adesso);

        assertNotNull(p.getId());
        assertFalse(p.isRicorrente());
        assertEquals(1, archivio.getPrenotazioni().size());

        assertThrows(ConflittoPrenotazioneException.class, () -> gestore.inserisciSingola(
                aula1, docente2, TipoAttivita.ESAME, "Appello", data, fascia09_11, adesso));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciSingolaNelPassatoLanciaValidazioneException() {
        LocalDate ieri = LocalDate.of(2026, 5, 31);
        assertThrows(ValidazioneException.class, () -> gestore.inserisciSingola(
                aula1, docente1, TipoAttivita.LEZIONE, "Analisi", ieri, fascia09_11, adesso));
    }

    @Test
    public void testInserisciRicorrenteAtomica() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        LocalDate termine = LocalDate.of(2026, 6, 22);

        gestore.inserisciSingola(aula1, docente2, TipoAttivita.SEMINARIO, "Seminario",
                LocalDate.of(2026, 6, 15), fascia09_11, adesso);

        ConflittoPrenotazioneException ex = assertThrows(ConflittoPrenotazioneException.class, () ->
                gestore.inserisciRicorrente(
                        aula1, docente1, TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia09_11, adesso));

        assertEquals(1, ex.getConflitti().size());
        assertEquals(LocalDate.of(2026, 6, 15), ex.getConflitti().get(0).getData());
        assertEquals(1, archivio.getPrenotazioni().size());

        List<Prenotazione> serie = gestore.inserisciRicorrente(
                aula2, docente1, TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia09_11, adesso);
        assertEquals(3, serie.size());
        assertTrue(serie.get(0).isRicorrente());
        assertEquals(serie.get(0).getIdSerie(), serie.get(1).getIdSerie());
        assertEquals(serie.get(0).getIdSerie(), serie.get(2).getIdSerie());
    }

    @Test
    public void testModificaOccorrenzaESerieFutura() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        LocalDate termine = LocalDate.of(2026, 6, 22);
        List<Prenotazione> serie = gestore.inserisciRicorrente(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia09_11, adesso);

        Prenotazione modSingola = gestore.modificaOccorrenza(
                serie.get(0).getId(), aula1, docente1, TipoAttivita.LEZIONE, "Corso Mod", inizio, fascia11_13, adesso);
        assertEquals(fascia11_13, modSingola.getFasciaOraria());

        LocalDateTime dopoPrima = LocalDateTime.of(2026, 6, 12, 10, 0);
        List<Prenotazione> modSerie = gestore.modificaSerieFutura(
                serie.get(1).getId(), aula2, docente1, TipoAttivita.ESAME, "Esame Serie", fascia11_13, dopoPrima);

        assertEquals(2, modSerie.size());
        assertEquals(aula2, modSerie.get(0).getAula());
        assertEquals(aula2, modSerie.get(1).getAula());
    }

    @Test
    public void testCancellaOccorrenzaECancellaSerieFuturaPreservaStorico() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        LocalDate termine = LocalDate.of(2026, 6, 22);
        List<Prenotazione> serie = gestore.inserisciRicorrente(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia09_11, adesso);

        LocalDateTime dopoPrima = LocalDateTime.of(2026, 6, 12, 10, 0);
        gestore.cancellaSerieFutura(serie.get(1).getId(), dopoPrima);

        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals(LocalDate.of(2026, 6, 8), archivio.getPrenotazioni().get(0).getData());

        gestore.cancellaOccorrenza(serie.get(0).getId());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCercaAuleLibereECascateFuture() throws Exception {
        LocalDate data = LocalDate.of(2026, 6, 10);
        gestore.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Lezione", data, fascia09_11, adesso);

        List<Aula> libere = gestore.cercaAuleLibere(data, fascia09_11, 50, LocalDate.of(2026, 6, 1));
        assertEquals(List.of(aula2), libere);

        assertTrue(gestore.cercaAuleLibere(data, fascia09_11, 100, LocalDate.of(2026, 6, 1)).isEmpty());

        FiltroPrenotazioni filtroDocente = new FiltroPrenotazioni(null, docente1.getCodiceIdentificativo(), null, null, null);
        assertEquals(1, gestore.cercaFuture(filtroDocente, adesso).size());
        gestore.cancellaFuture(filtroDocente, adesso);
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testConflittoStessoDocenteEAulaNonDisponibile() throws Exception {
        LocalDate data = LocalDate.of(2026, 6, 10);
        gestore.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Corso 1", data, fascia09_11, adesso);

        // Stesso docente in un'altra aula alla stessa ora -> ConflittoPrenotazioneException
        assertThrows(ConflittoPrenotazioneException.class, () ->
                gestore.inserisciSingola(aula2, docente1, TipoAttivita.ESAME, "Esame", data, fascia09_11, adesso));

        // Aula non disponibile -> ConflittoPrenotazioneException
        aula2.impostaNonDisponibile(LocalDate.of(2026, 6, 20));
        assertThrows(ConflittoPrenotazioneException.class, () ->
                gestore.inserisciSingola(aula2, docente2, TipoAttivita.SEMINARIO, "Seminario", data, fascia09_11, adesso));
    }

    @Test
    public void testModificaOccorrenzaESerieFuturaRollbackSuConflitto() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        LocalDate termine = LocalDate.of(2026, 6, 22);
        List<Prenotazione> serie = gestore.inserisciRicorrente(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso", inizio, termine, fascia09_11, adesso);

        // Modifica sullo STESSO slot (solo denominazione): l'auto-esclusione evita falsi conflitti
        Prenotazione stessaFascia = gestore.modificaOccorrenza(
                serie.get(0).getId(), aula1, docente1, TipoAttivita.LEZIONE, "Corso Rinominato", inizio, fascia09_11, adesso);
        assertEquals("Corso Rinominato", stessaFascia.getDenominazione());

        // Prenotazione bloccante su aula2 nella seconda data della serie (15 giugno, 11:00-13:00)
        gestore.inserisciSingola(aula2, docente2, TipoAttivita.ESAME, "Blocco",
                LocalDate.of(2026, 6, 15), fascia11_13, adesso);

        // Modifica serie futura fallisce atomicamente: nessuna occorrenza della serie viene spostata su aula2
        assertThrows(ConflittoPrenotazioneException.class, () ->
                gestore.modificaSerieFutura(serie.get(0).getId(), aula2, docente1, TipoAttivita.LEZIONE, "Spostata", fascia11_13, adesso));

        assertEquals(3, gestore.cerca(new FiltroPrenotazioni("F01", null, null, null, null)).size());
        assertEquals(4, gestore.elencaTutte().size());
    }

    @Test
    public void testErroriValidazioneRicorrenteECercaAuleLibere() {
        LocalDate data = LocalDate.of(2026, 6, 10);

        // Termine <= inizio o inizio nel passato
        assertThrows(ValidazioneException.class, () ->
                gestore.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Corso", data, data, fascia09_11, adesso));
        assertThrows(ValidazioneException.class, () ->
                gestore.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                        LocalDate.of(2026, 5, 20), data, fascia09_11, adesso));

        // Parametri invalidi su cercaAuleLibere
        assertThrows(ValidazioneException.class, () -> gestore.cercaAuleLibere(null, fascia09_11, null, LocalDate.of(2026, 6, 1)));
        assertThrows(ValidazioneException.class, () -> gestore.cercaAuleLibere(data, null, null, LocalDate.of(2026, 6, 1)));
        assertThrows(ValidazioneException.class, () -> gestore.cercaAuleLibere(data, fascia09_11, 0, LocalDate.of(2026, 6, 1)));
    }
}