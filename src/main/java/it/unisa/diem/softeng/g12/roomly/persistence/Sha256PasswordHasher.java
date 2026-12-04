package it.unisa.diem.softeng.g12.roomly.persistence;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * @brief Implementazione di PasswordHaser basata sull'algoritmo SHA-256 con salt (RNF02).
 * Sha256PasswordHasher
 */
public class Sha256PasswordHasher implements  PasswordHasher{
    
    private static final String ALGORITMO = "SHA-256";
    private static final int LUNGHEZZA_SALT_BYTE = 16;
    private final SecureRandom secureRandom = new SecureRandom();
    
    /**
     * @brief Calcola l'hash SHA-256 (con salt) della password in chiaro.
     * @param passwordInChiaro Password da cifrare.
     * @return Stringa contenente salt e hash codificati.
     */
    @Override 
    public String hash(String passwordInChiaro){
        if (passwordInChiaro == null) {
            throw new IllegalArgumentException("La password in chiaro non puo' essere nulla.");
        }
        byte[] salt = new byte[LUNGHEZZA_SALT_BYTE];
        secureRandom.nextBytes(salt);

        byte[] digest = calcolaDigest(salt, passwordInChiaro);
        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashBase64 = Base64.getEncoder().encodeToString(digest);
        return saltBase64 + ":" + hashBase64;
    }

    /**
     * @brief Verifica la corrispondenza tra password in chiaro e hash SHA-256 salvato.
     * @param passwordInChiaro Password da controllare.
     * @param hashSalvato Hash precedentemente generato e salvato.
     * @return true se la credenziali coincidono, false altrimenti.
     */
    @Override 
    public boolean verifica(String passwordInChiaro, String hashSalvato){
    if (passwordInChiaro == null || hashSalvato == null || hashSalvato.isBlank()) {
        return false;
    }
    String[] parti = hashSalvato.split(":", -1);
    if (parti.length != 2 || parti[0].isEmpty() || parti[1].isEmpty()) {
        return false;
    }
    try {
        byte[] salt = Base64.getDecoder().decode(parti[0]);
        byte[] hashAtteso = Base64.getDecoder().decode(parti[1]);
        if (salt.length == 0 || hashAtteso.length == 0) {
            return false;
        }
        byte[] hashCalcolato = calcolaDigest(salt, passwordInChiaro);
        return MessageDigest.isEqual(hashAtteso, hashCalcolato);
    } catch (IllegalArgumentException e) {
        return false;
    }
}
    private byte[] calcolaDigest(byte[] salt, String passwordInChiaro) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITMO);
            md.update(salt);
            return md.digest(passwordInChiaro.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo crittografico non disponibile: " + ALGORITMO, e);
        }
    }
}
