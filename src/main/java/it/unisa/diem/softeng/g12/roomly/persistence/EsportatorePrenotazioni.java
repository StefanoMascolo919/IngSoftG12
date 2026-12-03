package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import java.nio.file.Path;
import java.util.List;

/**
 * @brief Contratto astratto per l'esportazione dell'elenco delle prenotazioni (RF15).
 * EsportatorePrenotazioni
 */

public interface EsportatorePrenotazioni {
    
    /**
     * @brief Esporta la lista delle prenotazioni verso il file di destinazione indicato.
     * @param prenotazioni Elenco delle prenotazioni da esportare.
     * @param destinazione Percorso del file di output da generare.
     * @throws PersistenzaException Se si verifica un errore durante la scrittura del file.
     */
    void esporta(List<Prenotazione> prenotazioni, Path destinazione) throws PersistenzaException;
}
