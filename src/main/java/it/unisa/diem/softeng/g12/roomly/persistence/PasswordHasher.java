package it.unisa.diem.softeng.g12.roomly.persistence;

/**
 * @brief Contratto astratto epr l'hashing e la verifica delle password (RNF02).
 * Isola l'algoritmo crittografico utilizzato, impedendo il sabataggio in chiaro delle credenziali nell'archivio.
 * PasswordHasher
 */
public interface PasswordHasher {
    /**
     * @brief Calcola l'hash crittografico di una password in chiaro
     * @param passwordInChiaro Password inserita dall'utente.
     * @return Rappresentazione hash della password da salvare in archivio.
     */
    String hash(String passwordInChiaro);
    /**
     * @brief Verifica se una password in chiaro corrisponde a un hash salvato.
     * @param passwordInChiaro Password inserita in fase di autenticazione.
     * @param hashSalvato Hash memorizzato nell'account utente.
     * @return true se la password corrisponde, false altrimenti.
     */
    boolean verifica(String passwordInChiaro, String hashSalvato);
}
