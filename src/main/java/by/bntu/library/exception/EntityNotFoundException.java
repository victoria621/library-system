package by.bntu.library.exception;

/**
 * Запрошенная сущность не найдена.
 */
public class EntityNotFoundException extends LibraryException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
