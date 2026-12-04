package it.unisa.diem.softeng.g12.roomly.persistence;

import it.unisa.diem.softeng.g12.roomly.persistence.PasswordHasher;

/**
 * @brief Implementazione di PasswordHaser basata sull'algoritmo SHA-256 con salt (RNF02).
 * Sha256PasswordHasher
 */
public class Sha256PasswordHasher implements  PasswordHasher{
    /**
     * @brief Calcola l'hash SHA-256 (con salt) della password in chiaro.
     * @param passwordInChiaro Password da cifrare.
     * @return Stringa contenente salt e hash codificati.
     */
    @Override 
    public String hash(String passwordInChiaro){
        throw new UnsupportedOperationException("da implementare");
    }

    /**
     * @brief Verifica la corrispondenza tra password in chiaro e hash SHA-256 salvato.
     * @param passwordInChiaro Password da controllare.
     * @param hashSalvato Hash precedentemente generato e salvato.
     * @return true se la credenziali coincidono, false altrimenti.
     */
    @Override 
    public boolean verifica(String passwordInChiaro, String hashSalvato){
        throw new UnsupportedOperationException("da implementare"); 
    }
}
