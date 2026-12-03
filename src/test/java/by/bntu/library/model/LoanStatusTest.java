package by.bntu.library.model;

import by.bntu.library.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanStatusTest {

    @Test
    void issuedCanBecomeOverdueOrReturned() {
        assertTrue(LoanStatus.ISSUED.canTransitionTo(LoanStatus.OVERDUE));
        assertTrue(LoanStatus.ISSUED.canTransitionTo(LoanStatus.RETURNED));
    }

    @Test
    void overdueCanOnlyBeReturned() {
        assertTrue(LoanStatus.OVERDUE.canTransitionTo(LoanStatus.RETURNED));
        assertFalse(LoanStatus.OVERDUE.canTransitionTo(LoanStatus.ISSUED));
    }

    @Test
    void returnedIsFinalState() {
        assertFalse(LoanStatus.RETURNED.canTransitionTo(LoanStatus.ISSUED));
        assertThrows(BusinessRuleException.class, () -> LoanStatus.RETURNED.requireTransitionTo(LoanStatus.OVERDUE));
    }

    @Test
    void activeStatuses() {
        assertTrue(LoanStatus.ISSUED.isActive());
        assertTrue(LoanStatus.OVERDUE.isActive());
        assertFalse(LoanStatus.RETURNED.isActive());
    }
}
