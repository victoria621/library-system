package by.bntu.library.service;

import by.bntu.library.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {

    @Test
    void isbn13ChecksumIsVerified() {
        assertTrue(Validator.isValidIsbn13("978-0-306-40615-7"));
        assertFalse(Validator.isValidIsbn13("978-0-306-40615-8"));
        assertFalse(Validator.isValidIsbn13("12345"));
    }

    @Test
    void passwordPolicy() {
        assertTrue(Validator.isStrongPassword("Secret123"));
        assertFalse(Validator.isStrongPassword("short1"));
        assertFalse(Validator.isStrongPassword("onlyletters"));
        assertFalse(Validator.isStrongPassword("12345678"));
    }

    @Test
    void collectsAllErrors() {
        ValidationException e = assertThrows(ValidationException.class, () -> new Validator()
                .notBlank("Имя", " ", 10)
                .range("Год", 1000, 1450, 2026)
                .matches("Телефон", "abc", Validator.PHONE, "цифры")
                .throwIfInvalid());
        assertEquals(3, e.getErrors().size());
    }

    @Test
    void patternsAcceptValidAndRejectInvalid() {
        assertTrue(Validator.PHONE.matcher("+375291234567").matches());
        assertFalse(Validator.PHONE.matcher("12-34").matches());
        assertTrue(Validator.CARD_NUMBER.matcher("20260001").matches());
        assertFalse(Validator.CARD_NUMBER.matcher("2026").matches());
        assertTrue(Validator.FULL_NAME.matcher("Иванов Иван Иванович").matches());
        assertFalse(Validator.FULL_NAME.matcher("12345").matches());
    }
}
