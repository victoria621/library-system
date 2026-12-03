package by.bntu.library.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher(1000);

    @Test
    void correctPasswordMatches() {
        String salt = hasher.generateSalt();
        String hash = hasher.hash("Secret123", salt);
        assertTrue(hasher.matches("Secret123", salt, hash));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        String salt = hasher.generateSalt();
        assertFalse(hasher.matches("Other456", salt, hasher.hash("Secret123", salt)));
    }

    @Test
    void saltsAreUniqueAndChangeHash() {
        String s1 = hasher.generateSalt();
        String s2 = hasher.generateSalt();
        assertNotEquals(s1, s2);
        assertNotEquals(hasher.hash("Secret123", s1), hasher.hash("Secret123", s2));
        assertEquals(hasher.hash("Secret123", s1), hasher.hash("Secret123", s1));
    }
}
