package by.bntu.library.exception;

/**
 * Ошибка уровня доступа к данным (обёртка над {@link java.sql.SQLException}).
 */
public class DataAccessException extends LibraryException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
