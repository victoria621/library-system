package by.bntu.library.exception;

/**
 * Базовый класс иерархии исключений предметной области.
 */
public class LibraryException extends RuntimeException {

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
