package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import java.nio.file.Path;

/**
 * @brief Implementazione di ArchivioRepository basata su file locale (RF08, V01).
 * Prevede il salvataggio atomico tramite file temporanea (.tmp) per evitare la corruzione dell'archivio esistente
 * in caso di errore di I/o (RNF03).
 * FileArchivioRepository
 */
public class FileArchivioRepository implements ArchivioRepository{
    private final Path percorsoFile;
    /**
     * @brief Crea una repository associato a uno specifico percorso su file system.
     * @param percorsoFile Percorso del file di archivio locale.
     */
    public FileArchivioRepository(Path percorsoFile){
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Restituisce il percorso del file gestito dal repository.
     * @return Percors del file di archivio.
     */
    public Path getPercorsoFile(){
        return percorsoFile;
    }
    /**
     * @brief Carica l'archivio dal file locale (o restituisce un archivio vuoto se il file non esiste).
     * @return L'archivio caricato.
     * @throws PersistenzaException In caso di errore di lettura o file corrotto.
     */
    @Override 
    public ArchivioDati carica() throws PersistenzaException{
        throw new UnsupportedOperationException(); //da implementare
    }

    /**
     * @brief Salva l'archivio su file locale in modo atomico tramite file temporaneo (RNF03).
     * @param archivio L'archivio dati da serializzare.
     * @throws PersistenzaException In caso di errore di scrittura o spostamento del file.
     */
    @Override 
    public void salva(ArchivioDati archivio) throws PersistenzaException{
        throw new UnsupportedOperationException(); //da implementare
    }
}
