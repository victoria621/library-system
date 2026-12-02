package by.bntu.library.exception;

/**
 * Ошибка аутентификации (неверные данные или истекшая сессия).
 */
public class AuthenticationException extends LibraryException {

    public AuthenticationException(String message) {
        super(message);
    }
}
