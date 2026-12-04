package it.unisa.diem.softeng.g12.roomly.service;

import it.unisa.diem.softeng.g12.roomly.persistence.PasswordHasher;
import it.unisa.diem.softeng.g12.roomly.model.ArchivioDati;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.Operatore;
import it.unisa.diem.softeng.g12.roomly.model.Ruolo;
import it.unisa.diem.softeng.g12.roomly.model.Utente;
import it.unisa.diem.softeng.g12.roomly.model.exception.AutorizzazioneException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;

/**
 * @brief Gestisce autenticazione, sessione utente e controllo dei permessi (RF09, RNF02).
 * ServizioAutenticazione
 */
public class ServizioAutenticazione {
    private final ArchivioDati archivio;
    private final PasswordHasher hasher;
    private Utente utenteCorrente;

    /**
     * @brief Inizializza il servizio di autenticazione in modalita' ospite (STUDENTE).
     * @param archivio Archivio dati contenente l'operatore e i docenti registrati.
     * @param hasher Componente per l'hashing e la verifica delle password.
     */
    public ServizioAutenticazione(ArchivioDati archivio, PasswordHasher hasher){
        this.archivio = archivio;
        this.hasher = hasher;
        this.utenteCorrente = null;
    }

    /**
     * @brief Verifica se esiste gia' l'unico account Operatore nel sistema (RF09.d).
     * @return true se l'Operatore e' stato creato, false al primo avvio.
     */
    public boolean esisteOperatore() {
        return archivio.getOperatore() != null;
    }

    /**
     * @brief Crea l'unico account Operatore al primo avvio dell'applicazione (RF09.d).
     * @param email E-mail istituzionale dell'Operatore.
     * @param password Password scelta in chiaro (verra' salvata come hash).
     * @throws ValidazioneException Se e-mail o password non sono valide
     * @throws AutorizzazioneException Se un account Operatore esiste già.
     */
    public void creaOperatoreIniziale(String email, String password) 
    throws ValidazioneException, AutorizzazioneException {
        if(esisteOperatore()){
            throw new AutorizzazioneException("L'account Operatore esiste già.");
        }
        String emailValida = ValidatoreEmail.normalizzaEValida(email);

        if (password == null || password.isBlank()){
            throw new ValidazioneException("La password e' obbligatoria.");
        }
        String passwordHash = hasher.hash(password);
        archivio.setOperatore(new Operatore(emailValida, passwordHash));
    }
    
    /**
     * @brief Autentica un Docente o l'Operatore tramite e-mail e password (RF09.b).
     * @param email E-mail istituzionale dell'utente.
     * @param password Password in chiaro.
     * @return L'istanza di Utente autenticata.
     * @throws AutorizzazioneException Se le credenziali non sono valide.
     */
    public Utente login(String email, String password) throws AutorizzazioneException {
        String emailCercata = ValidatoreEmail.normalizza(email);

        Operatore op = archivio.getOperatore();
        if(op != null && op.getEmail().equals(emailCercata) && hasher.verifica(password, op.getPasswordHash())){
            this.utenteCorrente = op;
            return op;
        }

        for(Docente d: archivio.getDocenti().values()){
            if(d.getEmail().equals(emailCercata) && hasher.verifica(password, d.getPasswordHash())){
                this.utenteCorrente = d;
                return d;
            }
        }

        throw new AutorizzazioneException("Credenziali non valide.");
    }

    /**
     * @brief Termina la sessione corrente e riporta l'applicazione in vista Studente (RF09.c).
     */
    public void logout() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Consente al Docente o all'Operatore autenticato di modificare la propria password (RF09.e).
     * @param passwordAttuale Password corrente per verificare l'identità.
     * @param nuovaPassword Nuova password scelta.
     * @throws AutorizzazioneException Se nessun utente è autenticato o la password attuale è errata.
     * @throws ValidazioneException Se la nuova password non rispetta i criteri minimi.
     */
    public void cambiaPassword(String passwordAttuale, String nuovaPassword)
            throws AutorizzazioneException, ValidazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'utente attualmente autenticato.
     * @return Utente loggato, oppure null se si opera come Studente ospite.
     */
    public Utente getUtenteCorrente() {
        return utenteCorrente;
    }

    /**
     * @brief Restituisce il ruolo attivo nella sessione corrente (STUDENTE di default).
     * @return Ruolo corrente.
     */
    public Ruolo getRuoloCorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica che la sessione attiva possieda il ruolo richiesto (RNF02).
     * @param ruoloAtteso Ruolo necessario per eseguire l'operazione.
     * @throws AutorizzazioneException Se il ruolo corrente non corrisponde a quello atteso.
     */
    public void richiediRuolo(Ruolo ruoloAtteso) throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il Docente autenticato verificando che il ruolo attivo sia DOCENTE.
     * @return Il Docente attualmente loggato.
     * @throws AutorizzazioneException Se non e' autenticato alcun Docente.
     */
    public Docente richiediDocenteCorrente() throws AutorizzazioneException {
        throw new UnsupportedOperationException("Da implementare");
    }
    
}
