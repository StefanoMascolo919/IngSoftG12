package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.FiltroPrenotazioni;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.StatoRichiesta;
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

public class GestoreRichiesteTest {

    private ArchivioDati archivio;
    private GestorePrenotazioni gestorePrenotazioni;
    private GestoreRichieste gestoreRichieste;
    private Aula aula1;
    private Docente docente1;
    private Docente docente2;
    private LocalDateTime adesso;
    private FasciaOraria fascia09_11;

    @BeforeEach
    public void setUp() throws Exception {
        archivio = new ArchivioDati();
        VerificatoreSovrapposizioni verificatore = new VerificatoreSovrapposizioni();
        gestorePrenotazioni = new GestorePrenotazioni(archivio, verificatore);
        gestoreRichieste = new GestoreRichieste(archivio, verificatore, gestorePrenotazioni);

        aula1 = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        archivio.getAule().put(aula1.getCodiceIdentificativo(), aula1);

        docente1 = new Docente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "hash1");
        docente2 = new Docente("D002", "l.bianchi@unisa.it", "Luigi", "Bianchi", "hash2");
        archivio.getDocenti().put(docente1.getCodiceIdentificativo(), docente1);
        archivio.getDocenti().put(docente2.getCodiceIdentificativo(), docente2);

        adesso = LocalDateTime.of(2026, 6, 1, 8, 0);
        fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
    }

    @Test
    public void testInviaEApprovaRichiestaSingola() throws Exception {
        LocalDate data = LocalDate.of(2026, 6, 10);
        RichiestaPrenotazione r = gestoreRichieste.inviaRichiesta(
                aula1, docente1, TipoAttivita.LEZIONE, "Lezione Extra", data, null, fascia09_11, adesso);

        assertEquals(StatoRichiesta.IN_ATTESA, r.getStato());
        assertEquals(1, gestoreRichieste.elencaInAttesa().size());
        assertEquals(1, gestoreRichieste.elencaPerDocente("D001").size());

        List<Prenotazione> create = gestoreRichieste.approva(r.getId(), adesso);
        assertEquals(1, create.size());
        assertEquals(StatoRichiesta.APPROVATA, r.getStato());
        assertTrue(gestoreRichieste.elencaInAttesa().isEmpty());
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInviaEApprovaRichiestaRicorrente() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        LocalDate termine = LocalDate.of(2026, 6, 22); // 3 settimane

        RichiestaPrenotazione r = gestoreRichieste.inviaRichiesta(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso Ricorrente", inizio, termine, fascia09_11, adesso);

        List<Prenotazione> create = gestoreRichieste.approva(r.getId(), adesso);

        assertEquals(3, create.size());
        assertEquals(StatoRichiesta.APPROVATA, r.getStato());
        assertTrue(create.get(0).isRicorrente());
        assertEquals(create.get(0).getIdSerie(), create.get(1).getIdSerie());
        assertEquals(create.get(0).getIdSerie(), create.get(2).getIdSerie());
    }

    @Test
    public void testApprovaConConflittoSopravvenutoMantieneInAttesa() throws Exception {
        LocalDate data = LocalDate.of(2026, 6, 10);
        RichiestaPrenotazione r = gestoreRichieste.inviaRichiesta(
                aula1, docente1, TipoAttivita.ESAME, "Appello", data, null, fascia09_11, adesso);

        // Nel frattempo l'Operatore prenota direttamente lo stesso slot
        gestorePrenotazioni.inserisciSingola(
                aula1, docente2, TipoAttivita.SEMINARIO, "Seminario", data, fascia09_11, adesso);

        assertThrows(ConflittoPrenotazioneException.class, () -> gestoreRichieste.approva(r.getId(), adesso));
        assertEquals(StatoRichiesta.IN_ATTESA, r.getStato());
    }

    @Test
    public void testInviaConConflittoONelPassatoLanciaEccezione() throws Exception {
        LocalDate data = LocalDate.of(2026, 6, 10);
        gestorePrenotazioni.inserisciSingola(aula1, docente2, TipoAttivita.LEZIONE, "Occupata", data, fascia09_11, adesso);

        // Conflitto già presente al momento dell'invio -> ConflittoPrenotazioneException
        assertThrows(ConflittoPrenotazioneException.class, () ->
                gestoreRichieste.inviaRichiesta(aula1, docente1, TipoAttivita.ESAME, "Appello", data, null, fascia09_11, adesso));

        // Data nel passato -> ValidazioneException
        assertThrows(ValidazioneException.class, () ->
                gestoreRichieste.inviaRichiesta(aula1, docente1, TipoAttivita.ESAME, "Passato",
                        LocalDate.of(2026, 5, 31), null, fascia09_11, adesso));
    }

    @Test
    public void testRifiutaManualeEScadute() throws Exception {
        RichiestaPrenotazione r1 = gestoreRichieste.inviaRichiesta(
                aula1, docente1, TipoAttivita.LEZIONE, "Lezione 1",
                LocalDate.of(2026, 6, 5), null, fascia09_11, adesso);
        RichiestaPrenotazione r2 = gestoreRichieste.inviaRichiesta(
                aula1, docente2, TipoAttivita.LEZIONE, "Lezione 2",
                LocalDate.of(2026, 6, 20), null, fascia09_11, adesso);

        // Il 6 giugno r1 e' scaduta
        int scadute = gestoreRichieste.rifiutaScadute(LocalDateTime.of(2026, 6, 6, 10, 0));
        assertEquals(1, scadute);
        assertEquals(StatoRichiesta.RIFIUTATA, r1.getStato());

        // Rifiuto manuale di r2
        gestoreRichieste.rifiuta(r2.getId());
        assertEquals(StatoRichiesta.RIFIUTATA, r2.getStato());
        assertThrows(ValidazioneException.class, () -> gestoreRichieste.rifiuta(r2.getId()));
    }

    @Test
    public void testApprovaRichiestaScadutaLaRifiutaAutomaticamenteENullSafe() throws Exception {
        RichiestaPrenotazione r = gestoreRichieste.inviaRichiesta(
                aula1, docente1, TipoAttivita.LEZIONE, "Lezione", LocalDate.of(2026, 6, 5), null, fascia09_11, adesso);

        // Il 6 giugno si prova ad approvarla: deve diventare RIFIUTATA e lanciare ValidazioneException
        assertThrows(ValidazioneException.class, () ->
                gestoreRichieste.approva(r.getId(), LocalDateTime.of(2026, 6, 6, 10, 0)));
        assertEquals(StatoRichiesta.RIFIUTATA, r.getStato());

        // Casi null/blank
        assertTrue(gestoreRichieste.elencaPerDocente(null).isEmpty());
        assertTrue(gestoreRichieste.elencaPerDocente("  ").isEmpty());
        assertEquals(0, gestoreRichieste.rifiutaScadute(null));
    }

    @Test
    public void testCercaERifiutaInAttesaConFiltro() throws Exception {
        gestoreRichieste.inviaRichiesta(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso Ricorrente",
                LocalDate.of(2026, 6, 8), LocalDate.of(2026, 6, 22), fascia09_11, adesso);

        FiltroPrenotazioni filtroAula = new FiltroPrenotazioni("F01", null, null, null, null);
        assertEquals(1, gestoreRichieste.cercaInAttesa(filtroAula).size());

        gestoreRichieste.rifiutaInAttesa(filtroAula);
        assertTrue(gestoreRichieste.elencaInAttesa().isEmpty());
    }
}