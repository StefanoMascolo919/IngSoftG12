package it.unisa.diem.softeng.g12.roomly.model;

/**
 * @brief Rappresenta l'unico account amministrativo del dipartimento (Operatore).
 */

public class Operatore extends Utente {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'account Operatore con e-mail e hash della password.
     * @param email E-mail istituzionale dell'operatore.
     * @param passwordHash Hash della password dell'operatore.
     */
    public Operatore(String email, String passwordHash){
        super(email, passwordHash);
    }

    /**
     * @brief Restituisce il ruolo operatore
     * @return  Ruolo.OPERATORE.
     */
    @Override
    public Ruolo getRuolo(){
        return Ruolo.OPERATORE;
    }
}
