package by.bntu.library.exception;

import java.util.List;

/**
 * Ошибка валидации входных данных. Содержит список всех найденных нарушений.
 */
public class ValidationException extends LibraryException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    public ValidationException(String error) {
        this(List.of(error));
    }

    public List<String> getErrors() {
        return errors;
    }
}
