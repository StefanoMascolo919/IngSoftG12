package it.unisa.diem.softeng.g12.roomly.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per Sha256PasswordHasher (RF09, RNF02).
 */
class Sha256PasswordHasherTest {

    private PasswordHasher hasher;

    @BeforeEach
    public void setUp() {
        hasher = new Sha256PasswordHasher();
    }

    @Test
    void testHashNonInChiaroEVerificaPositiva() {
        String password = "PasswordSicura2026!";
        String hash = hasher.hash(password);

        assertNotNull(hash);
        assertFalse(hash.isBlank());
        assertNotEquals(password, hash);
        assertTrue(hasher.verifica(password, hash));
    }

    @Test
    void testHashConPasswordNullaLanciaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(null));
    }

    @Test
    void testStessaPasswordProduceHashDiversiGrazieAlSalt() {
        String password = "PasswordSicura2026!";
        String hash1 = hasher.hash(password);
        String hash2 = hasher.hash(password);

        assertNotEquals(hash1, hash2);
        assertTrue(hasher.verifica(password, hash1));
        assertTrue(hasher.verifica(password, hash2));
    }

    @ParameterizedTest
    @ValueSource(strings = {":soloHash", "soloSalt:", "a:b:c", "!!!:???"})
    void testVerificaConHashMalformatoOBase64InvalidoRestituisceFalse(String hashMalformato) {
        assertFalse(hasher.verifica("Segreta123", hashMalformato));
    }

    @ParameterizedTest
    @ValueSource(strings = {"passwordSicura2026!", "PasswordSicura2026", "altro", ""})
    void testVerificaConPasswordErrataRestituisceFalse(String tentativoErrato) {
        String hash = hasher.hash("PasswordSicura2026!");

        assertFalse(hasher.verifica(tentativoErrato, hash));
    }

    @Test
    void testVerificaConParametriNulliOMalformatiRestituisceFalse() {
        String hash = hasher.hash("Segreta123");

        assertFalse(hasher.verifica(null, hash));
        assertFalse(hasher.verifica("Segreta123", null));
        assertFalse(hasher.verifica("Segreta123", ""));
        assertFalse(hasher.verifica("Segreta123", "formato-non-valido"));
    }
}