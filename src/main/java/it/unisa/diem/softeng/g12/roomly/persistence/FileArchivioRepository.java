package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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
        if (percorsoFile == null) {
            throw new PersistenzaException("Il percorso del file di archivio non puo' essere nullo.");
        }
        if (!Files.exists(percorsoFile)) {
            return new ArchivioDati();
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(percorsoFile)))) {
            Object letto = in.readObject();
            if (!(letto instanceof ArchivioDati)) {
                throw new PersistenzaException("Formato del file di archivio non valido: " + percorsoFile);
            }
            return (ArchivioDati) letto;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenzaException("Errore durante il caricamento dell'archivio da: " + percorsoFile, e);
        }
    }

    /**
     * @brief Salva l'archivio su file locale in modo atomico tramite file temporaneo (RNF03).
     * @param archivio L'archivio dati da serializzare.
     * @throws PersistenzaException In caso di errore di scrittura o spostamento del file.
     */
    @Override 
    public void salva(ArchivioDati archivio) throws PersistenzaException{
        if (archivio == null) {
            throw new PersistenzaException("Impossibile salvare un archivio nullo.");
        }
        if (percorsoFile == null) {
            throw new PersistenzaException("Il percorso del file di archivio non puo' essere nullo.");
        }
        if (percorsoFile.getFileName() == null) {
            throw new PersistenzaException("Il percorso del file di archivio non e' valido: " + percorsoFile);
        }
        Path parent = percorsoFile.getParent();
        Path tempFile = percorsoFile.resolveSibling(percorsoFile.getFileName().toString() + ".tmp");

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(tempFile)))) {
                out.writeObject(archivio);
                out.flush();
            }
            try {
                Files.move(tempFile, percorsoFile,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, percorsoFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {
                // Ignora eventuali errori nella pulizia del file temporaneo
            }
            throw new PersistenzaException("Errore durante il salvataggio dell'archivio su: " + percorsoFile, e);
        }
    }
}
