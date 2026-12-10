package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VerificatoreSovrapposizioniTest {

    private VerificatoreSovrapposizioni verificatore;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private FasciaOraria fascia09_11;
    private FasciaOraria fascia10_12;
    private FasciaOraria fascia11_13;

    @BeforeEach
    public void setUp() throws Exception {
        verificatore = new VerificatoreSovrapposizioni();
        aula1 = new Aula("F01", "Aula F1", "Edificio F", "Terra", 100, "");
        aula2 = new Aula("F02", "Aula F2", "Edificio F", "Primo", 60, "");
        docente1 = new Docente("D001", "m.rossi@unisa.it", "Mario", "Rossi", "hash1");
        docente2 = new Docente("D002", "l.bianchi@unisa.it", "Luigi", "Bianchi", "hash2");
        fascia09_11 = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        fascia10_12 = new FasciaOraria(LocalTime.of(10, 0), LocalTime.of(12, 0));
        fascia11_13 = new FasciaOraria(LocalTime.of(11, 0), LocalTime.of(13, 0));
    }

    @Test
    public void testVerificaSovrapposizioniAulaDocenteEContiguita() {
        LocalDate data = LocalDate.of(2026, 6, 10);
        Prenotazione esistente = new Prenotazione(
                "P1", null, aula1, docente1, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);
        List<Prenotazione> esistenti = List.of(esistente);

        assertTrue(verificatore.verifica(
                aula1, docente1, List.of(data), fascia11_13, Collections.emptySet(), esistenti).isEmpty());

        List<ConflittoPrenotazione> conflittiAula = verificatore.verifica(
                aula1, docente2, List.of(data), fascia10_12, Collections.emptySet(), esistenti);
        assertEquals(1, conflittiAula.size());

        List<ConflittoPrenotazione> conflittiDocente = verificatore.verifica(
                aula2, docente1, List.of(data), fascia10_12, Collections.emptySet(), esistenti);
        assertEquals(1, conflittiDocente.size());

        assertTrue(verificatore.verifica(
                aula1, docente1, List.of(data), fascia10_12, Set.of("P1"), esistenti).isEmpty());
    }

    @Test
    public void testVerificaAulaNonDisponibileEIsAulaLibera() {
        LocalDate data = LocalDate.of(2026, 6, 10);
        aula1.impostaNonDisponibile(LocalDate.of(2026, 6, 20));

        assertFalse(verificatore.isAulaLibera(aula1, data, fascia09_11, Collections.emptyList()));
        assertEquals(1, verificatore.verifica(
                aula1, docente1, List.of(data), fascia09_11, Collections.emptySet(), Collections.emptyList()).size());

        assertTrue(verificatore.isAulaLibera(aula2, data, fascia09_11, Collections.emptyList()));
    }

    @Test
    public void testGeneraDateRicorrenza() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        LocalDate termine = LocalDate.of(2026, 6, 22);
        List<LocalDate> date = verificatore.generaDateRicorrenza(inizio, termine);
        assertEquals(List.of(
                LocalDate.of(2026, 6, 8),
                LocalDate.of(2026, 6, 15),
                LocalDate.of(2026, 6, 22)), date);

        assertThrows(ValidazioneException.class, () -> verificatore.generaDateRicorrenza(inizio, inizio));
        assertThrows(ValidazioneException.class, () -> verificatore.generaDateRicorrenza(null, termine));
    }

    @Test
    public void testConflittoSimultaneoAulaEDocenteERipristinoEsatto() {
        LocalDate data = LocalDate.of(2026, 6, 10);
        Prenotazione esistente = new Prenotazione(
                "P1", null, aula1, docente1, TipoAttivita.LEZIONE, "Corso", data, fascia09_11);

        // Stessa aula E stesso docente -> genera 2 conflitti distinti
        List<ConflittoPrenotazione> doppi = verificatore.verifica(
                aula1, docente1, List.of(data), fascia10_12, Collections.emptySet(), List.of(esistente));
        assertEquals(2, doppi.size());

        // Aula indisponibile fino esattamente al 10 giugno -> il 10 giugno è disponibile
        aula2.impostaNonDisponibile(data);
        assertTrue(verificatore.isAulaLibera(aula2, data, fascia09_11, Collections.emptyList()));

        // Difese su parametri null
        assertTrue(verificatore.verifica(null, docente1, List.of(data), fascia09_11, null, null).isEmpty());
        assertFalse(verificatore.isAulaLibera(null, data, fascia09_11, Collections.emptyList()));
    }

    @Test
    public void testGeneraDateRicorrenzaIntervalloNonMultiploDiSette() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 6, 8);
        // 10 giorni dopo (18 giugno): deve generare solo 8 e 15 giugno (il 22 supera il termine)
        List<LocalDate> date = verificatore.generaDateRicorrenza(inizio, LocalDate.of(2026, 6, 18));
        assertEquals(List.of(LocalDate.of(2026, 6, 8), LocalDate.of(2026, 6, 15)), date);

        // Termine precedente a inizio -> ValidazioneException
        assertThrows(ValidazioneException.class, () -> verificatore.generaDateRicorrenza(inizio, inizio.minusDays(1)));
    }
}