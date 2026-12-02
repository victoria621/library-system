package by.bntu.library.exception;

/**
 * Нарушено бизнес-правило предметной области.
 */
public class BusinessRuleException extends LibraryException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
