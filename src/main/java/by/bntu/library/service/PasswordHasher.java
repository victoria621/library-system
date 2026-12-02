package by.bntu.library.service;

import by.bntu.library.exception.LibraryException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Хеширование паролей: PBKDF2WithHmacSHA256 с уникальной случайной солью. */
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    private final int iterations;
    private final SecureRandom random = new SecureRandom();

    public PasswordHasher(int iterations) {
        this.iterations = iterations;
    }

    public String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public String hash(String password, String salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt),
                iterations, KEY_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new LibraryException("Не удалось вычислить хеш пароля", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Сравнение хешей за постоянное время. */
    public boolean matches(String password, String salt, String expectedHash) {
        byte[] actual = hash(password, salt).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] expected = expectedHash.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expected);
    }
}
