package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;

/**
 * @brief Contratto astroatto per la persostenza dell'archivio applicativo di ROOMLY (RF08).
 * Disaccoppia i servizi di dominio dal meccanisco fiisco di lettura/scrittura su disco e consente l'iniezione
 * di implementazioni fittizie nei test JUNIT (RNF04).
 * ArchivioRepository
 */
public interface ArchivioRepository {
    /**
     * @brief Carica l'archivio dati dalla sorgente persistente (RF08.a).
     * @return L'istanza di ArchivioDati caricata (o un archivio vuoto se al primo avvio).
     * @throws PersistenzaException Se si verifica un errore di lettura o deserializzazione.
     */
    ArchivioDati carica() throws PersistenzaException;

    /**
     * @brief Salva l'intero stato dell'archivio sulla sorgente persistente (RF08.b).
     * @param archivio L'archivio dati da salvare.
     * @throws PersistenzaException Se si verifica un errore di scrittura su disco (RNF03).
     */
    void salva(ArchivioDati archivio) throws PersistenzaException;
}
