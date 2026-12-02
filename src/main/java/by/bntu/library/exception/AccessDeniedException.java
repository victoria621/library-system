package by.bntu.library.exception;

/**
 * Недостаточно прав для выполнения операции.
 */
public class AccessDeniedException extends LibraryException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
