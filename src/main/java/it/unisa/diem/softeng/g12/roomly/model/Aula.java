package it.unisa.diem.softeng.g12.roomly.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * @brief Rappresenta un'aula del dipartimento universitario in ROOMLY.
 * 
 * Custodisce l'anagrafica (con codice identificativo immutabile) e gestisce direttamente lo stato di disponibilità
 * e l'eventuale ripristino automatico alla data prevista (RF03, RF14).
 */
public class Aula implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String codiceIdentificativo;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;
    private String noteDotazioni;
    private StatoAula stato;
    private LocalDate dataRipristino;

    /**
     * @brief Crea una nuova aula in stato DISPONIBILE.
     * @param codiceIdentificativo Codice univoco immutabile dell'aula
     * @param nome Nome descrittivo dell'aula
     * @param edificio Edificio in cui è posta l'aula.
     * @param piano Piano dell'edificio.
     * @param capienza Numero massimo di posti a sedere.
     * @param noteDotazioni Note opzionali sulle dotazioni tecniche (proiettore, LIM, ecc.)
     */
    public Aula(String codiceIdentificativo, String nome, String edificio, String piano, int capienza, String noteDotazioni){
        this.codiceIdentificativo = codiceIdentificativo;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
        this.noteDotazioni = noteDotazioni;
        this.stato = StatoAula.DISPONIBILE;
        this.dataRipristino = null;                         //aula appena creata: è già disponibile
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula
     * @return Codice identificativo.
     */
    public String getCodiceIdentificativo(){
        return codiceIdentificativo;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param nome Nuovo nome.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce l'edificio dell'aula.
     * @return Edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Aggiorna l'edificio dell'aula.
     * @param edificio Nuovo edificio.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Piano.
     */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Aggiorna il piano dell'aula.
     * @param piano Nuovo piano.
     */
    public void setPiano(String piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza massima in posti.
     * @return Numero di posti.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna la capienza massima in posti.
     * @param capienza Nuova capienza.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce le note sulle dotazioni tecniche dell'aula.
     * @return Note dotazioni (può essere null o vuota).
     */
    public String getNoteDotazioni() {
        return noteDotazioni;
    }

    /**
     * @brief Aggiorna le note sulle dotazioni tecniche.
     * @param noteDotazioni Nuove note dotazioni.
     */
    public void setNoteDotazioni(String noteDotazioni) {
        this.noteDotazioni = noteDotazioni;
    }

    /**
     * @brief Restituisce lo stato corrente di disponibilità dell'aula.
     * @return StatoAula.DISPONIBILE oppure StatoAula.NON_DISPONIBILE.
     */
    public StatoAula getStato() {
        return stato;
    }

    /**
     * @brief Restituisce la data prevista di ripristino della disponibilità.
     * @return Data di ripristino, oppure null se l'aula è disponibile o non ha una data di fine indisponibilità.
     */
    public LocalDate getDataRipristino() {
        return dataRipristino;
    }

    /**
     * @brief Imposta l'aula come temporaneamente non disponibile.
     * @param dataRipristino Data di ripristino automatico (può essere null se a tempo indeterminato).
     */
    public void impostaNonDisponibile(LocalDate dataRipristino) {
        this.stato = StatoAula.NON_DISPONIBILE;
        this.dataRipristino = dataRipristino;
    }

    /**
     * @brief Ripristina manualmente l'aula allo stato DISPONIBILE azzerando la data di ripristino.
     */
    public void ripristinaDisponibilita() {
        this.stato = StatoAula.DISPONIBILE;
        this.dataRipristino = null;
    }

    /**
     * @brief Verifica se l'aula è prenotabile in una determinata data.
     * 
     * Restituisce true se l'aula è già DISPONIBILE oppure se la data richiesta è uguale
     * o successiva alla dataRipristino prevista (RF14).
     * 
     * @param data La data da controllare.
     * @return true se l'aula risulta disponibile in quella data, altrimenti false
     */
    public boolean isDisponibileInData(LocalDate data){
        if(stato == StatoAula.DISPONIBILE){
            return true;                    //aula disponibile: restituisce true
        }
        if (data == null || dataRipristino == null){ //se non è disponibile, controlliamo perché
            return false;                   //data non valida oppure aula non disponibile a tempo indeterminato
        }
        return !data.isBefore(dataRipristino); //se la data di Ripristino c'è, si controlla se la data richiesta è uguale o successiva a quella di ripristino.
    }

    /**
     * @brief Riporta automaticamente l'aula a DISPONIBILE se la data corrente ha raggiunto dataRipristino.
     * @param dataCorrente La data odierna rispetto a cui valutare la scadenza
     * @return true se lo stato è stato aggiornato a DISPONIBILE, false se non è cambiato nulla.
     */
    public boolean aggiornaStatoSeScaduto(LocalDate dataCorrente){
        if(stato == StatoAula.NON_DISPONIBILE && dataRipristino!=null && dataCorrente!=null
                && !dataCorrente.isBefore(dataRipristino)) {
            ripristinaDisponibilita();
            return true;
        }
        return false;
    }

    /**
     * @brief Due oggetti sono uguali se hanno lo stesso codice identificativo.
     * @param o Oggetto da confrontare.
     * @return true se o ha lo stesso codice identificativo, false altrimenti.
     */
    @Override 
    public boolean equals(Object o){
        if(this==o){
            return true;
        }
        if (!(o instanceof Aula)){
            return false;
        }
        Aula that = (Aula) o;
        return Objects.equals(codiceIdentificativo, that.codiceIdentificativo);
    }

    /**
     * @brief Codice hash coerente con equals, calcolato su codice identificativo.
     * @return Il codice hash.
     */
    @Override 
    public int hashCode(){
        return Objects.hash(codiceIdentificativo);
    }

    /**
     * @brief Rappresentazione testuale per i messaggi e il debug.
     * @return Una descrizione leggibile.
     */
    @Override 
    public String toString(){
        return codiceIdentificativo + " - " + nome + " (" + edificio + ", piano " + piano + ")";
    }
}
