package it.unisa.diem.softeng.g12.roomly.model;

import java.util.Objects;
/**
 * @brief Rappresenta un docente universitario registrato in ROOMLY.
 * 
 * Il codice identificativo è immutabile dopo la creazione (RF01.x.1).
 * Implementa Comparable per l'ordinamento alfabetico naturale per cognome e nome (RF02.a).
 */
public class Docente extends Utente implements Comparable<Docente>{
    private static final long serialVersionUID= 1L;
    private final String codiceIdentificativo;
    private String nome;
    private String cognome;

    /**
     * @brief Crea un nuovo docente con i relativi dati anagrafici e credenziali.
     * @param codiceIdentificativo Codice univoco immutabile del docente.
     * @param email E-mail istituzionale univoca del docente.
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * @param passwordHash Hash della password del docente.
     */

    public Docente(String codiceIdentificativo, String email, String nome, String cognome, String passwordHash){
        super(email, passwordHash);
        this.codiceIdentificativo = codiceIdentificativo;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * @brief Restituisce il codice identificativo univoco del docente.
     * @return Codice Identificativo.
     */
    public String getCodiceIdentificativo(){
        return codiceIdentificativo;
    }

    /**
     * @brief Restituisce il nome del docente
     * @return Nome.
     */
    public String getNome(){
        return nome;
    }

    /**
     * @brief Aggiorna il nome del docente.
     * @param nome Nuovo nome.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Cognome.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna il cognome del docente.
     * @param cognome Nuovo cognome.
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Restituisce il ruolo DOCENTE.
     * @return Ruolo.DOCENTE.
     */
    @Override 
    public Ruolo getRuolo(){
        return Ruolo.DOCENTE;
    }

    /**
     * @brief Ordina i docenti alfabeticamente per cognome, poi per nome
     * @param altro Il docente con cui confrontare.
     * @return Valore negativo se precede, 0 se uguale, positivo se segue.
     */
    @Override 
    public int compareTo(Docente altro){
        int cmpCognome = this.cognome.compareToIgnoreCase(altro.cognome);
        if(cmpCognome!=0){
            return cmpCognome;
        }
        int cmpNome = this.nome.compareToIgnoreCase(altro.nome);
        if( cmpNome != 0){
            return cmpNome;
        }
        return this.codiceIdentificativo.compareToIgnoreCase(altro.codiceIdentificativo);
    }

    /**
     * @brief Due oggetti sono uguali se hanno lo stesso codice identificativo.
     * @param o Oggetto da confrontare.
     * @return true se o ha lo stesso codice identificativo, false altrimenti.
     */
    @Override 
    public boolean equals(Object o){
        if(this == o){
            return true;
        }
        if(!(o instanceof Docente)){
            return false;
        }
        Docente that = (Docente) o;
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
        return cognome + " " + nome + " (" + codiceIdentificativo + ")";
    }
}
