package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @brief Centralizza il controllo delle sovrapposizioni temporali e della disponibilita' aule (RF06).
 *
 * Utilizzato sia per prenotazioni singole/ricorrenti sia per le richieste dei docenti (UC14).
 */
public class VerificatoreSovrapposizioni {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * @brief Verifica disponibilita' dell'aula e assenza di conflitti per aula e docente su un elenco di date (RF06).
     */
    public List<ConflittoPrenotazione> verifica(
            Aula aula,
            Docente docente,
            List<LocalDate> date,
            FasciaOraria fascia,
            Set<String> idPrenotazioniDaEscludere,
            Collection<Prenotazione> esistenti) {

        if (aula == null || docente == null || date == null || fascia == null) {
            return Collections.emptyList();
        }

        Set<String> esclusi = (idPrenotazioniDaEscludere != null)
                ? idPrenotazioniDaEscludere
                : Collections.emptySet();
        Collection<Prenotazione> prenotazioniEsistenti = (esistenti != null)
                ? esistenti
                : Collections.emptyList();

        List<ConflittoPrenotazione> conflitti = new ArrayList<>();

        for (LocalDate data : date) {
            if (data == null) {
                continue;
            }

            if (!aula.isDisponibileInData(data)) {
                String motivo;
                if (aula.getDataRipristino() != null) {
                    motivo = "Aula " + aula.getCodiceIdentificativo()
                            + " non disponibile fino al "
                            + aula.getDataRipristino().format(FORMATO_DATA);
                } else {
                    motivo = "Aula " + aula.getCodiceIdentificativo()
                            + " non disponibile (a tempo indeterminato)";
                }
                conflitti.add(new ConflittoPrenotazione(data, motivo, null));
            }

            for (Prenotazione p : prenotazioniEsistenti) {
                if (esclusi.contains(p.getId())) {
                    continue;
                }
                if (!data.equals(p.getData())) {
                    continue;
                }
                if (!fascia.sovrappone(p.getFasciaOraria())) {
                    continue;
                }

                if (aula.equals(p.getAula())) {
                    conflitti.add(new ConflittoPrenotazione(
                            data,
                            "Aula " + aula.getCodiceIdentificativo() + " gia' occupata",
                            p));
                }

                if (docente.equals(p.getDocente())) {
                    conflitti.add(new ConflittoPrenotazione(
                            data,
                            "Docente " + docente.getCognome() + " " + docente.getNome() + " gia' impegnato",
                            p));
                }
            }
        }

        return conflitti;
    }

    /**
     * @brief Controlla se una specifica aula e' disponibile e libera in una data e fascia oraria (RF04.c).
     */
    public boolean isAulaLibera(
            Aula aula,
            LocalDate data,
            FasciaOraria fascia,
            Collection<Prenotazione> esistenti) {

        if (aula == null || data == null || fascia == null) {
            return false;
        }
        if (!aula.isDisponibileInData(data)) {
            return false;
        }
        if (esistenti == null || esistenti.isEmpty()) {
            return true;
        }

        for (Prenotazione p : esistenti) {
            if (aula.equals(p.getAula())
                    && data.equals(p.getData())
                    && fascia.sovrappone(p.getFasciaOraria())) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Genera la sequenza settimanale di date da dataInizio fino a dataTermine compresa (RF05.x.4).
     */
    public List<LocalDate> generaDateRicorrenza(LocalDate dataInizio, LocalDate dataTermine)
            throws ValidazioneException {

        if (dataInizio == null || dataTermine == null) {
            throw new ValidazioneException("Le date di inizio e termine ricorrenza sono obbligatorie.");
        }
        if (!dataTermine.isAfter(dataInizio)) {
            throw new ValidazioneException("La data di termine ricorrenza deve essere successiva alla data iniziale.");
        }

        List<LocalDate> date = new ArrayList<>();
        LocalDate corrente = dataInizio;
        while (!corrente.isAfter(dataTermine)) {
            date.add(corrente);
            corrente = corrente.plusWeeks(1);
        }
        return date;
    }
}