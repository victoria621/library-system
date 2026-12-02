package by.bntu.library.model;

import by.bntu.library.exception.BusinessRuleException;

import java.util.EnumSet;
import java.util.Set;

/**
 * Жизненный цикл записи журнала выдачи с контролем допустимых переходов.
 * <pre>
 * ISSUED   -> OVERDUE | RETURNED
 * OVERDUE  -> RETURNED
 * RETURNED -> (конечное состояние)
 * </pre>
 */
public enum LoanStatus {
    ISSUED,
    OVERDUE,
    RETURNED;

    private Set<LoanStatus> allowedNext() {
        return switch (this) {
            case ISSUED -> EnumSet.of(OVERDUE, RETURNED);
            case OVERDUE -> EnumSet.of(RETURNED);
            case RETURNED -> EnumSet.noneOf(LoanStatus.class);
        };
    }

    public boolean canTransitionTo(LoanStatus next) {
        return allowedNext().contains(next);
    }

    public void requireTransitionTo(LoanStatus next) {
        if (!canTransitionTo(next)) {
            throw new BusinessRuleException(
                    "Недопустимый переход статуса выдачи: " + this + " -> " + next);
        }
    }

    /** Книга всё ещё находится у читателя. */
    public boolean isActive() {
        return this != RETURNED;
    }
}
