package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.Operatore;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.RichiestaPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.StatoRichiesta;
import it.unisa.diem.softeng.g12.roomly.model.TipoAttivita;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per FileArchivioRepository (RF08, RNF03).
 */
class FileArchivioRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void testCaricaPrimoAvvioConFileAssenteRestituisceArchivioVuoto() throws PersistenzaException {
        Path percorso = tempDir.resolve("sottocartella").resolve("archivio.dat");
        ArchivioRepository repository = new FileArchivioRepository(percorso);

        ArchivioDati archivio = repository.carica();

        assertNotNull(archivio);
        assertNull(archivio.getOperatore());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertTrue(archivio.getRichieste().isEmpty());
    }

    @Test
    void testParametriNulliEGetPercorsoFile() {
        Path percorso = tempDir.resolve("archivio.dat");
        FileArchivioRepository repoValido = new FileArchivioRepository(percorso);
        assertEquals(percorso, repoValido.getPercorsoFile());
        assertThrows(PersistenzaException.class, () -> repoValido.salva(null));

        FileArchivioRepository repoPercorsoNull = new FileArchivioRepository(null);
        assertThrows(PersistenzaException.class, repoPercorsoNull::carica);
        assertThrows(PersistenzaException.class, () -> repoPercorsoNull.salva(new ArchivioDati()));
    }

    @Test
    void testSalvaECaricaPreservaTutteLeCollezioni() throws PersistenzaException, ValidazioneException {
        Path percorso = tempDir.resolve("archivio.dat");
        ArchivioRepository repository = new FileArchivioRepository(percorso);

        ArchivioDati originale = new ArchivioDati();
        Operatore operatore = new Operatore("admin@unisa.it", "hash-op");
        originale.setOperatore(operatore);

        Docente docente = new Docente("D001", "mrossi@unisa.it", "Mario", "Rossi", "hash-doc");
        originale.getDocenti().put(docente.getCodiceIdentificativo(), docente);

        Aula aula = new Aula("A101", "Aula Magna", "Edificio F", "Terra", 200, "Proiettore");
        originale.getAule().put(aula.getCodiceIdentificativo(), aula);

        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(11, 0));
        LocalDate data = LocalDate.of(2026, 12, 15);

        Prenotazione prenotazione = new Prenotazione(
                "P001", null, aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", data, fascia);
        originale.getPrenotazioni().add(prenotazione);

        RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                "R001", aula, docente, TipoAttivita.ESAME, "Appello Dicembre", data.plusDays(7), fascia, null);
        originale.getRichieste().add(richiesta);

        repository.salva(originale);
        assertTrue(Files.exists(percorso));

        ArchivioDati caricato = repository.carica();

        assertNotNull(caricato.getOperatore());
        assertEquals("admin@unisa.it", caricato.getOperatore().getEmail());

        assertEquals(1, caricato.getDocenti().size());
        Docente docCaricato = caricato.getDocenti().get("D001");
        assertNotNull(docCaricato);
        assertEquals("Rossi", docCaricato.getCognome());

        assertEquals(1, caricato.getAule().size());
        Aula aulaCaricata = caricato.getAule().get("A101");
        assertNotNull(aulaCaricata);
        assertEquals(200, aulaCaricata.getCapienza());
        assertEquals(StatoAula.DISPONIBILE, aulaCaricata.getStato());

        assertEquals(1, caricato.getPrenotazioni().size());
        assertEquals("Ingegneria del Software", caricato.getPrenotazioni().get(0).getDenominazione());

        assertEquals(1, caricato.getRichieste().size());
        assertEquals(StatoRichiesta.IN_ATTESA, caricato.getRichieste().get(0).getStato());
    }

    @Test
    void testSovrascritturaAggiornaArchivioSenzaLasciareFileTemporanei() throws PersistenzaException, IOException {
        Path percorso = tempDir.resolve("archivio.dat");
        ArchivioRepository repository = new FileArchivioRepository(percorso);

        ArchivioDati primo = new ArchivioDati();
        primo.setOperatore(new Operatore("op1@unisa.it", "h1"));
        repository.salva(primo);

        ArchivioDati secondo = new ArchivioDati();
        secondo.setOperatore(new Operatore("op2@unisa.it", "h2"));
        repository.salva(secondo);

        ArchivioDati caricato = repository.carica();
        assertEquals("op2@unisa.it", caricato.getOperatore().getEmail());

        try (var files = Files.list(tempDir)) {
            assertEquals(1L, files.count());
        }
    }

    @Test
    void testCaricaFileCorrottoLanciaPersistenzaException() throws IOException {
        Path percorso = tempDir.resolve("corrotto.dat");
        Files.writeString(percorso, "contenuto non serializzato");
        ArchivioRepository repository = new FileArchivioRepository(percorso);

        assertThrows(PersistenzaException.class, repository::carica);
    }

    @Test
    void testCaricaFileConOggettoDiTipoErratoLanciaPersistenzaException() throws IOException {
        Path percorso = tempDir.resolve("tipo_errato.dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(percorso))) {
            out.writeObject("Non sono un ArchivioDati");
        }

        ArchivioRepository repository = new FileArchivioRepository(percorso);
        assertThrows(PersistenzaException.class, repository::carica);
    }

    @Test
    void testSalvaSuPercorsoNonValidoLanciaPersistenzaException() throws IOException {
        Path fileEsistente = tempDir.resolve("non_directory");
        Files.writeString(fileEsistente, "blocco");
        Path percorsoImpossibile = fileEsistente.resolve("archivio.dat");
        ArchivioRepository repository = new FileArchivioRepository(percorsoImpossibile);

        assertThrows(PersistenzaException.class, () -> repository.salva(new ArchivioDati()));
    }
}