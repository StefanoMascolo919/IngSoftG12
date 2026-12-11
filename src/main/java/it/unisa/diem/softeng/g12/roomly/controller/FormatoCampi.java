package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.FasciaOraria;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * @brief Conversione e controllo del formato dei campi inseriti nella GUI.
 *
 * Classe di supporto dei controller: raccoglie in un solo punto la lettura di
 * date (gg/mm/aaaa), ore (hh:mm) e numeri, così i controller non ripetono lo
 * stesso codice. Un campo nel formato sbagliato produce una ValidazioneException
 * con il nome del campo (RNF01).
 */
final class FormatoCampi {

    /** Formato delle date inserite nella GUI; STRICT rifiuta le date che non esistono, come 31/02 (con STRICT l'anno si scrive uuuu). */
    static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Formato delle ore mostrate e inserite nella GUI. */
    static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    private FormatoCampi() {
    }

    /**
     * @brief Legge una data obbligatoria.
     * @param testo testo inserito
     * @param campo nome del campo, per il messaggio di errore
     * @return la data letta
     * @throws ValidazioneException se il campo è vuoto o non è nel formato gg/mm/aaaa
     */
    static LocalDate data(String testo, String campo) throws ValidazioneException {
        if (testo == null || testo.isBlank()) {
            throw new ValidazioneException("Il campo '" + campo + "' è obbligatorio.");
        }
        try {
            return LocalDate.parse(testo.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new ValidazioneException("Il campo '" + campo + "' deve essere una data esistente nel formato gg/mm/aaaa.");
        }
    }

    /**
     * @brief Legge una data facoltativa.
     * @param testo testo inserito, eventualmente vuoto
     * @param campo nome del campo, per il messaggio di errore
     * @return la data letta, oppure null se il campo è vuoto
     * @throws ValidazioneException se il campo non è vuoto e non è nel formato gg/mm/aaaa
     */
    static LocalDate dataFacoltativa(String testo, String campo) throws ValidazioneException {
        if (testo == null || testo.isBlank()) {
            return null;
        }
        return data(testo, campo);
    }

    /**
     * @brief Legge un'ora obbligatoria.
     * @param testo testo inserito
     * @param campo nome del campo, per il messaggio di errore
     * @return l'ora letta
     * @throws ValidazioneException se il campo è vuoto o non è nel formato hh:mm
     */
    static LocalTime ora(String testo, String campo) throws ValidazioneException {
        if (testo == null || testo.isBlank()) {
            throw new ValidazioneException("Il campo '" + campo + "' è obbligatorio.");
        }
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            throw new ValidazioneException("Il campo '" + campo + "' deve essere nel formato hh:mm.");
        }
    }

    /**
     * @brief Legge ora di inizio e ora di fine e crea la fascia oraria.
     * @param inizio testo dell'ora di inizio
     * @param fine testo dell'ora di fine
     * @return la fascia oraria
     * @throws ValidazioneException se un'ora non è valida o l'inizio non precede la fine
     */
    static FasciaOraria fascia(String inizio, String fine) throws ValidazioneException {
        LocalTime oraInizio = ora(inizio, "Ora di inizio");
        LocalTime oraFine = ora(fine, "Ora di fine");
        return new FasciaOraria(oraInizio, oraFine);
    }

    /**
     * @brief Legge un numero intero non negativo, ad esempio una capienza.
     * @param testo testo inserito; vuoto vale 0
     * @param campo nome del campo, per il messaggio di errore
     * @return il numero letto
     * @throws ValidazioneException se il testo non è un numero intero non negativo
     */
    static int intero(String testo, String campo) throws ValidazioneException {
        if (testo == null || testo.isBlank()) {
            return 0;
        }
        try {
            int valore = Integer.parseInt(testo.trim());
            if (valore < 0) {
                throw new ValidazioneException("Il campo '" + campo + "' deve essere un numero intero non negativo.");
            }
            return valore;
        } catch (NumberFormatException e) {
            throw new ValidazioneException("Il campo '" + campo + "' deve essere un numero intero non negativo.");
        }
    }
}