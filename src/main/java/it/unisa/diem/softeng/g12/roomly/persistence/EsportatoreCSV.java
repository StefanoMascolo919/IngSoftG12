package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.exception.PersistenzaException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * @brief Implementazione di EsportatorePrenotazioni in formato CSV (RF15).
 *
 * Scrive per ogni prenotazione data, orario, aula, docente, tipo e denominazione dell'attività.
 */
public class EsportatoreCSV implements EsportatorePrenotazioni {

    private final String separatore = ";";

    /**
     * @brief Esporta l'elenco delle prenotazioni in un file CSV.
     * @param prenotazioni Elenco completo delle prenotazioni da esportare.
     * @param destinazione Percorso del file .csv di destinazione.
     * @throws PersistenzaException Se si verifica un errore di I/O durante la creazione del file.
     */
    @Override
    public void esporta(List<Prenotazione> prenotazioni, Path destinazione) throws PersistenzaException {
        if (prenotazioni == null) {
            throw new PersistenzaException("La lista delle prenotazioni da esportare non può essere nulla.");
        }
        if (destinazione == null) {
            throw new PersistenzaException("Il percorso di destinazione CSV non può essere nullo.");
        }

        try {
            Path parent = destinazione.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(destinazione, StandardCharsets.UTF_8)) {
                writer.write(String.join(separatore,
                        "Data", "Ora Inizio", "Ora Fine", "Aula", "Docente", "Tipo Attività", "Denominazione"));
                writer.newLine();

                for (Prenotazione p : prenotazioni) {
                    if (p == null) {
                        continue;
                    }
                    String data = (p.getData() != null) ? p.getData().toString() : "";
                    String oraInizio = (p.getFasciaOraria() != null && p.getFasciaOraria().getOraInizio() != null)
                            ? p.getFasciaOraria().getOraInizio().toString() : "";
                    String oraFine = (p.getFasciaOraria() != null && p.getFasciaOraria().getOraFine() != null)
                            ? p.getFasciaOraria().getOraFine().toString() : "";
                    String aula = (p.getAula() != null)
                            ? p.getAula().getCodiceIdentificativo() + " - " + p.getAula().getNome() : "";
                    String docente = (p.getDocente() != null)
                            ? p.getDocente().getCognome() + " " + p.getDocente().getNome() : "";
                    String tipo = (p.getTipoAttivita() != null) ? p.getTipoAttivita().name() : "";
                    String denominazione = (p.getDenominazione() != null) ? p.getDenominazione() : "";

                    String riga = String.join(separatore,
                            escapeCsv(data),
                            escapeCsv(oraInizio),
                            escapeCsv(oraFine),
                            escapeCsv(aula),
                            escapeCsv(docente),
                            escapeCsv(tipo),
                            escapeCsv(denominazione));

                    writer.write(riga);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenzaException("Errore durante l'esportazione CSV in: " + destinazione, e);
        }
    }

    /**
     * @brief Esegue l'escape di un campo testuale secondo le regole CSV (RFC 4180).
     */
    private String escapeCsv(String valore) {
        if (valore == null) {
            return "";
        }
        boolean richiedeVirgolette = valore.contains(separatore)
                || valore.contains("\"")
                || valore.contains("\n")
                || valore.contains("\r");
        if (!richiedeVirgolette) {
            return valore;
        }
        return "\"" + valore.replace("\"", "\"\"") + "\"";
    }
}