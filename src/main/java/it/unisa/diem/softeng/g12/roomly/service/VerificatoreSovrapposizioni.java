package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.ConflittoPrenotazione;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.Prenotazione;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * @brief Centralizza il controllo delle sovrapposizioni temporali e della disponibilita' aule (RF06).
 *
 * Utilizzato sia per prenotazioni singole/ricorrenti sia per le richieste dei docenti (UC06).
 */
public class VerificatoreSovrapposizioni {
    
    /**
     * @brief Verifica Disponibilita' dell'aulae assenza di conflitti pe raula e docente su un elenco di date (RF06).
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile dell'attivita'.
     * @param date Elenco delle date da controllare.
     * @param fascia Fascia oraria richiesta.
     * @param idPrenotazioniDaEscludere Eventuali ID di prenotazioni da ignorare durante una modifica (RF12).
     * @param esistenti Collezione delle prenotazioni confermate presenti in archivio.
     * @return Lista dei conflitti rilevati (vuota se tutte le date sono libere).
     */
    public List<ConflittoPrenotazione> verifica(
            Aula aula,
            Docente docente,
            List<LocalDate> date,
            FasciaOraria fascia,
            Set<String> idPrenotazioniDaEscludere,
            Collection<Prenotazione> esistenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Controlla se una specifica aula e' disponibile e libera in una data e fascia oraria (RF04.c).
     * @param aula Aula da verificare.
     * @param data Giorno richiesto.
     * @param fascia Fascia oraria richiesta.
     * @param esistenti Collezione delle prenotazioni confermate presenti in archivio.
     * @return true se l'aula e' disponibile e non occupata, false altrimenti.
     */
    public boolean isAulaLibera(
            Aula aula,
            LocalDate data,
            FasciaOraria fascia,
            Collection<Prenotazione> esistenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Genera la sequenza settimanale di date da dataInizio fino a dataTermine compresa (RF05.x.4).
     * @param dataInizio Data della prima occorrenza.
     * @param dataTermine Data limite della serie (deve seguire dataInizio).
     * @return Lista ordinata delle date generate ogni 7 giorni.
     * @throws ValidazioneException Se le date sono nulle o dataTermine non segue dataInizio.
     */
    public List<LocalDate> generaDateRicorrenza(LocalDate dataInizio, LocalDate dataTermine)
            throws ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
