package br.udesc.ceavi.progii.avicena.infrastructure.services.crypto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {

    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher(1_000);

    @Test
    void matchesOnlyTheHashedPassword() {
        String hash = hasher.hash("secret123");

        assertTrue(hasher.matches("secret123", hash));
        assertFalse(hasher.matches("secret124", hash));
    }

    @Test
    void saltsEveryHash() {
        assertNotEquals(hasher.hash("secret123"), hasher.hash("secret123"));
    }

    @Test
    void rejectsAMalformedHash() {
        assertFalse(hasher.matches("secret123", "plain"));
    }
}
