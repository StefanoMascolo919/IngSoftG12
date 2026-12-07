package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.exception.DuplicatoException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief Gestisce anagrafica, ricerca e disponibilita' delle aule (RF03, RF04.a-b, RF14).
 */
public class GestoreAule {

    private final ArchivioDati archivio;

    /**
     * @brief Inizializza il gestore delle aule.
     * @param archivio Archivio dati condiviso del sistema.
     */
    public GestoreAule(ArchivioDati archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Inserisce una nuova aula verificando i campi obbligatori e l'univocita' del codice (RF03.a).
     * @param codice Codice identificativo univoco e immutabile.
     * @param nome Nome dell'aula.
     * @param edificio Edificio in cui si trova l'aula.
     * @param piano Piano dell'edificio.
     * @param capienza Capienza massima (strettamente positiva).
     * @param note Note o dotazioni tecniche facoltative.
     * @param stato Stato iniziale scelto dall'Operatore (RF03.x.5).
     * @param dataRipristino Data di ripristino se lo stato e' NON_DISPONIBILE, altrimenti null (RF03.x.6).
     * @param oggi Data corrente, per verificare che la data di ripristino non sia passata.
     * @return L'Aula appena creata.
     * @throws ValidazioneException Se i campi obbligatori non sono validi o la capienza e' minore o uguale a 0.
     * @throws DuplicatoException Se esiste gia' un'aula con lo stesso codice.
     */
    public Aula inserisci(String codice, String nome, String edificio, String piano, int capienza, String note,
            StatoAula stato, LocalDate dataRipristino, LocalDate oggi)
            throws ValidazioneException, DuplicatoException {
        if (codice == null || codice.isBlank()) {
            throw new ValidazioneException("Il codice identificativo dell'aula e' obbligatorio.");
        }
        validaCampiAula(nome, edificio, piano, capienza);
        if (stato == null) {
            throw new ValidazioneException("Lo stato iniziale dell'aula e' obbligatorio.");
        }
        if (oggi == null) {
            throw new ValidazioneException("La data corrente di riferimento e' obbligatoria.");
        }
        if (stato == StatoAula.NON_DISPONIBILE && dataRipristino != null && dataRipristino.isBefore(oggi)) {
            throw new ValidazioneException("La data di ripristino non puo' essere antecedente a oggi.");
        }

        String codicePulito = codice.trim();
        if (archivio.getAule().containsKey(codicePulito)) {
            throw new DuplicatoException("Esiste gia' un'aula con codice: " + codicePulito);
        }

        String notePulite = (note == null || note.isBlank()) ? "" : note.trim();
        Aula nuova = new Aula(
                codicePulito,
                nome.trim(),
                edificio.trim(),
                piano.trim(),
                capienza,
                notePulite);

        if (stato == StatoAula.NON_DISPONIBILE) {
            nuova.impostaNonDisponibile(dataRipristino);
        } else {
            nuova.ripristinaDisponibilita();
        }

        archivio.getAule().put(codicePulito, nuova);
        return nuova;
    }

    /**
     * @brief Modifica i dati di un'aula esistente mantenendone invariato il codice (RF03.b).
     * @param codice Codice identificativo dell'aula da modificare.
     * @param nome Nuovo nome.
     * @param edificio Nuovo edificio.
     * @param piano Nuovo piano.
     * @param capienza Nuova capienza (strettamente positiva).
     * @param note Nuove note o dotazioni.
     * @return L'Aula aggiornata.
     * @throws ValidazioneException Se l'aula non esiste o i nuovi dati non sono validi.
     */
    public Aula modifica(String codice, String nome, String edificio, String piano, int capienza, String note)
            throws ValidazioneException {
        Aula aula = trovaPerCodice(codice);
        validaCampiAula(nome, edificio, piano, capienza);

        aula.setNome(nome.trim());
        aula.setEdificio(edificio.trim());
        aula.setPiano(piano.trim());
        aula.setCapienza(capienza);
        aula.setNoteDotazioni((note == null || note.isBlank()) ? "" : note.trim());
        return aula;
    }

    /**
     * @brief Rimuove un'aula dall'anagrafica attiva (RF03.c).
     * @param codice Codice identificativo dell'aula da rimuovere.
     * @throws ValidazioneException Se l'aula non esiste in archivio.
     */
    public void rimuovi(String codice) throws ValidazioneException {
        Aula aula = trovaPerCodice(codice);
        archivio.getAule().remove(aula.getCodiceIdentificativo());
    }

    /**
     * @brief Imposta un'aula come NON_DISPONIBILE con data di ripristino facoltativa (RF14.a).
     * @param codice Codice identificativo dell'aula.
     * @param dataRipristino Data facoltativa di riapertura (null se a tempo indeterminato).
     * @param oggi Data corrente per verificare che la data di ripristino non sia passata.
     * @throws ValidazioneException Se l'aula non esiste o la data di ripristino e' antecedente a oggi.
     */
    public void impostaIndisponibilita(String codice, LocalDate dataRipristino, LocalDate oggi)
            throws ValidazioneException {
        Aula aula = trovaPerCodice(codice);
        if (oggi == null) {
            throw new ValidazioneException("La data corrente di riferimento e' obbligatoria.");
        }
        if (dataRipristino != null && dataRipristino.isBefore(oggi)) {
            throw new ValidazioneException("La data di ripristino non puo' essere antecedente a oggi.");
        }
        aula.impostaNonDisponibile(dataRipristino);
    }

    /**
     * @brief Ripristina manualmente lo stato DISPONIBILE di un'aula (RF14.b).
     * @param codice Codice identificativo dell'aula.
     * @throws ValidazioneException Se l'aula non esiste in archivio.
     */
    public void ripristinaDisponibilita(String codice) throws ValidazioneException {
        Aula aula = trovaPerCodice(codice);
        aula.ripristinaDisponibilita();
    }

    /**
     * @brief Riporta automaticamente a DISPONIBILE tutte le aule la cui data di ripristino e' stata raggiunta (RF14).
     * @param oggi Data corrente di riferimento.
     * @return true se almeno un'aula ha cambiato stato, false altrimenti.
     */
    public boolean aggiornaStatoDisponibilita(LocalDate oggi) {
        if (oggi == null) {
            return false;
        }
        boolean modificataAlmenoUna = false;
        for (Aula aula : archivio.getAule().values()) {
            if (aula.aggiornaStatoSeScaduto(oggi)) {
                modificataAlmenoUna = true;
            }
        }
        return modificataAlmenoUna;
    }

    /**
     * @brief Cerca e restituisce un'aula tramite il suo codice identificativo.
     * @param codice Codice identificativo dell'aula.
     * @return L'Aula corrispondente.
     * @throws ValidazioneException Se l'aula non e' presente in archivio.
     */
    public Aula trovaPerCodice(String codice) throws ValidazioneException {
        if (codice == null || codice.isBlank()) {
            throw new ValidazioneException("Il codice identificativo dell'aula e' obbligatorio.");
        }
        Aula trovata = archivio.getAule().get(codice.trim());
        if (trovata == null) {
            throw new ValidazioneException("Nessuna aula trovata con codice: " + codice.trim());
        }
        return trovata;
    }

    /**
     * @brief Aggiorna gli stati scaduti e restituisce tutte le aule censite (RF04.a).
     * @param oggi Data corrente di riferimento.
     * @return Lista delle aule.
     */
    public List<Aula> elenca(LocalDate oggi) {
        aggiornaStatoDisponibilita(oggi);
        return new ArrayList<>(archivio.getAule().values());
    }

    /**
     * @brief Filtra le aule per testo su nome/codice e/o per capienza minima (RF04.b).
     * @param testoNomeOCodice Testo parziale da cercare su nome o codice (null se non filtrato).
     * @param capienzaMinima Numero minimo di posti richiesto (null se non filtrato).
     * @param oggi Data corrente di riferimento.
     * @return Lista delle aule corrispondenti ai criteri.
     */
    public List<Aula> cerca(String testoNomeOCodice, Integer capienzaMinima, LocalDate oggi) {
        aggiornaStatoDisponibilita(oggi);

        boolean hasTesto = testoNomeOCodice != null && !testoNomeOCodice.isBlank();
        String filtroTesto = hasTesto ? testoNomeOCodice.trim().toLowerCase(Locale.ROOT) : "";

        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : archivio.getAule().values()) {
            if (capienzaMinima != null && aula.getCapienza() < capienzaMinima) {
                continue;
            }
            if (hasTesto) {
                String codice = aula.getCodiceIdentificativo() != null
                        ? aula.getCodiceIdentificativo().toLowerCase(Locale.ROOT)
                        : "";
                String nome = aula.getNome() != null
                        ? aula.getNome().toLowerCase(Locale.ROOT)
                        : "";
                if (!codice.contains(filtroTesto) && !nome.contains(filtroTesto)) {
                    continue;
                }
            }
            risultato.add(aula);
        }
        return risultato;
    }

    private void validaCampiAula(String nome, String edificio, String piano, int capienza)
            throws ValidazioneException {
        if (nome == null || nome.isBlank()) {
            throw new ValidazioneException("Il nome dell'aula e' obbligatorio.");
        }
        if (edificio == null || edificio.isBlank()) {
            throw new ValidazioneException("L'edificio dell'aula e' obbligatorio.");
        }
        if (piano == null || piano.isBlank()) {
            throw new ValidazioneException("Il piano dell'aula e' obbligatorio.");
        }
        if (capienza <= 0) {
            throw new ValidazioneException("La capienza dell'aula deve essere strettamente maggiore di zero.");
        }
    }
}