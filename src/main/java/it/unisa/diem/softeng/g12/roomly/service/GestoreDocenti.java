package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.exception.DuplicatoException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.persistence.PasswordHasher;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * @brief Gestisce l'anagrafica dei docenti, la validazione dei dati e le ricerche (RF01, RF02).
 */
public class GestoreDocenti {
    private final ArchivioDati archivio;
    private final PasswordHasher hasher;

    /**
     * @brief Inizializza il gestore dei docenti.
     * @param archivio Archivio dei dati condiviso dal sistema.
     * @param hasher Componente per l'hashing della password provvisoria (RNF02).
     */
    public GestoreDocenti(ArchivioDati archivio, PasswordHasher hasher) {
        this.archivio = archivio;
        this.hasher = hasher;
    }

    /**
     * @brief Inserisce un nuovo docente verificando formato e univocita' di codice ed e-mail (RF01.a).
     * @param codice Codice identificativo univoco e immutabile del docente.
     * @param email E-mail istituzionale del docente.
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * @param passwordProvvisoria Password iniziale in chiaro (verra' salvata come hash).
     * @return Il Docente appena registrato.
     * @throws ValidazioneException Se uno dei campi obbligatori e' vuoto o l'e-mail ha formato non valido.
     * @throws DuplicatoException Se esiste gia' un docente con lo stesso codice o un account con la stessa e-mail.
     */
    public Docente inserisci(String codice, String email, String nome, String cognome, String passwordProvvisoria)
            throws ValidazioneException, DuplicatoException {
        if (codice == null || codice.isBlank()) {
            throw new ValidazioneException("Il codice identificativo del docente e' obbligatorio.");
        }
        if (nome == null || nome.isBlank()) {
            throw new ValidazioneException("Il nome del docente e' obbligatorio.");
        }
        if (cognome == null || cognome.isBlank()) {
            throw new ValidazioneException("Il cognome del docente e' obbligatorio.");
        }
        if (passwordProvvisoria == null || passwordProvvisoria.isBlank()) {
            throw new ValidazioneException("La password provvisoria e' obbligatoria.");
        }

        String codicePulito = codice.trim();
        if (archivio.getDocenti().containsKey(codicePulito)) {
            throw new DuplicatoException("Esiste gia' un docente con codice: " + codicePulito);
        }

        String emailValida = ValidatoreEmail.normalizzaEValida(email);
        for (Docente esistente : archivio.getDocenti().values()) {
            if (esistente.getEmail().equals(emailValida)) {
                throw new DuplicatoException("E-mail gia' registrata: " + emailValida);
            }
        }
        if (archivio.getOperatore() != null && archivio.getOperatore().getEmail().equals(emailValida)) {
            throw new DuplicatoException("E-mail gia' usata dall'Operatore: " + emailValida);
        }

        Docente nuovo = new Docente(
                codicePulito,
                emailValida,
                nome.trim(),
                cognome.trim(),
                hasher.hash(passwordProvvisoria));
        archivio.getDocenti().put(codicePulito, nuovo);
        return nuovo;
    }

    /**
     * @brief Modifica e-mail, nome e cognome di un docente esistente (RF01.b).
     * @param codice Codice identificativo immutabile del docente da modificare.
     * @param nuovaEmail Nuova e-mail istituzionale.
     * @param nuovoNome Nuovo nome.
     * @param nuovoCognome Nuovo cognome.
     * @return Il Docente aggiornato.
     * @throws ValidazioneException Se il docente non esiste, i campi sono vuoti o l'e-mail e' malformata.
     * @throws DuplicatoException Se la nuova e-mail e' gia' associata a un altro utente.
     */
    public Docente modifica(String codice, String nuovaEmail, String nuovoNome, String nuovoCognome)
            throws ValidazioneException, DuplicatoException {
        Docente docente = trovaPerCodice(codice);
        if (nuovoNome == null || nuovoNome.isBlank()) {
            throw new ValidazioneException("Il nome del docente e' obbligatorio.");
        }
        if (nuovoCognome == null || nuovoCognome.isBlank()) {
            throw new ValidazioneException("Il cognome del docente e' obbligatorio.");
        }

        String emailValida = ValidatoreEmail.normalizzaEValida(nuovaEmail);
        for (Docente altro : archivio.getDocenti().values()) {
            if (!altro.getCodiceIdentificativo().equals(docente.getCodiceIdentificativo())
                    && altro.getEmail().equals(emailValida)) {
                throw new DuplicatoException("E-mail gia' registrata: " + emailValida);
            }
        }
        if (archivio.getOperatore() != null && archivio.getOperatore().getEmail().equals(emailValida)) {
            throw new DuplicatoException("E-mail gia' usata dall'Operatore: " + emailValida);
        }

        docente.setEmail(emailValida);
        docente.setNome(nuovoNome.trim());
        docente.setCognome(nuovoCognome.trim());
        return docente;
    }

    /**
     * @brief Rimuove un docente dall'anagrafica attiva tramite il suo codice (RF01.c).
     * @param codice Codice identificativo del docente da rimuovere.
     * @throws ValidazioneException Se il codice e' vuoto o non corrisponde ad alcun docente.
     */
    public void rimuovi(String codice) throws ValidazioneException {
        Docente docente = trovaPerCodice(codice);
        archivio.getDocenti().remove(docente.getCodiceIdentificativo());
    }

    /**
     * @brief Cerca e restituisce un docente tramite il suo codice identificativo.
     * @param codice Codice identificativo del docente.
     * @return Il Docente corrispondente.
     * @throws ValidazioneException Se il codice e' vuoto o il docente non e' presente in archivio.
     */
    public Docente trovaPerCodice(String codice) throws ValidazioneException {
        if (codice == null || codice.isBlank()) {
            throw new ValidazioneException("Il codice identificativo del docente e' obbligatorio.");
        }
        Docente trovato = archivio.getDocenti().get(codice.trim());
        if (trovato == null) {
            throw new ValidazioneException("Nessun docente trovato con codice: " + codice.trim());
        }
        return trovato;
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti ordinati alfabeticamente per cognome e nome (RF02.a).
     * @return Lista ordinata di docenti.
     */
    public List<Docente> elencaOrdinati() {
        List<Docente> risultato = new ArrayList<>(archivio.getDocenti().values());
        Collections.sort(risultato);
        return risultato;
    }

    /**
     * @brief Cerca i docenti tramite corrispondenza parziale case-insensitive su cognome o codice (RF02.b).
     * @param criterio Testo di ricerca.
     * @return Lista ordinata dei docenti trovati.
     */
    public List<Docente> cerca(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return elencaOrdinati();
        }
        String filtro = criterio.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultato = new ArrayList<>();
        for (Docente docente : archivio.getDocenti().values()) {
            String cognome = docente.getCognome() != null ? docente.getCognome().toLowerCase(Locale.ROOT) : "";
            String codice = docente.getCodiceIdentificativo() != null
                    ? docente.getCodiceIdentificativo().toLowerCase(Locale.ROOT)
                    : "";
            if (cognome.contains(filtro) || codice.contains(filtro)) {
                risultato.add(docente);
            }
        }
        Collections.sort(risultato);
        return risultato;
    }
}