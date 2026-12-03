package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import java.nio.file.Path;
import java.util.List;

/**
 * @brief Implementazioni di EsportatorePrenotazioni in formato CSV (RF15).
 * Scrive per ogni prenotazione data, orario, aula, docente, tipo e denominazione dell'attivita'.
 * EsportatoreCSV
 */
public class EsportatoreCSV  implements EsportatorePrenotazioni {
    /**
     * @brief Esporta l'elenco delle prenotazioni in un file CSV
     * @param prenotazioni Elenco completo delle prenotazioni da esportare.
     * @param destinazione Percorso del file .csv di destinazione
     * @throws PersistenzaException Se si verifica un errore di I/O durante la creazione del file.
     */
    @Override 
    public void esporta (List<Prenotazione> prenotazioni, Path destinazione) throws PersistenzaException{
        throw new UnsupportedOperationException(); //da implementare
    }
}
