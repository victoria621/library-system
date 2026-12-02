package by.bntu.library.service;

import by.bntu.library.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Накопитель ошибок валидации. Все проверки выполняются в Java (слой Service),
 * после чего {@link #throwIfInvalid()} выбрасывает единое исключение со списком нарушений.
 */
public final class Validator {

    public static final Pattern FULL_NAME = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,148}[\\p{L}.]$");
    public static final Pattern CARD_NUMBER = Pattern.compile("^\\d{8}$");
    public static final Pattern STUDENT_GROUP = Pattern.compile("^[\\p{L}\\d-]{3,20}$");
    public static final Pattern PHONE = Pattern.compile("^\\+?\\d{9,15}$");
    public static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.-]{3,30}$");

    private final List<String> errors = new ArrayList<>();

    public Validator notBlank(String field, String value, int maxLength) {
        if (value == null || value.isBlank()) {
            errors.add("Поле «" + field + "» обязательно для заполнения");
        } else if (value.trim().length() > maxLength) {
            errors.add("Поле «" + field + "» не должно превышать " + maxLength + " символов");
        }
        return this;
    }

    public Validator matches(String field, String value, Pattern pattern, String hint) {
        if (value != null && !value.isBlank() && !pattern.matcher(value.trim()).matches()) {
            errors.add("Поле «" + field + "» заполнено неверно: " + hint);
        }
        return this;
    }

    public Validator range(String field, long value, long min, long max) {
        if (value < min || value > max) {
            errors.add("Поле «" + field + "» должно быть в диапазоне от " + min + " до " + max);
        }
        return this;
    }

    public Validator check(boolean condition, String message) {
        if (!condition) {
            errors.add(message);
        }
        return this;
    }

    public void throwIfInvalid() {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    /** Приводит ISBN к виду без пробелов и дефисов. */
    public static String digitsOnly(String isbn) {
        return isbn == null ? "" : isbn.replace("-", "").replace(" ", "");
    }

    /** Проверка ISBN-13: 13 цифр и корректная контрольная цифра. */
    public static boolean isValidIsbn13(String isbn) {
        String digits = digitsOnly(isbn);
        if (!digits.matches("\\d{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            sum += (digits.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
        }
        return (10 - sum % 10) % 10 == digits.charAt(12) - '0';
    }

    /** Пароль: не менее 8 символов, минимум одна буква и одна цифра. */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean letter = password.chars().anyMatch(Character::isLetter);
        boolean digit = password.chars().anyMatch(Character::isDigit);
        return letter && digit;
    }
}
