package by.bntu.library.service;

import by.bntu.library.dto.IssueRequest;
import by.bntu.library.dto.LoanDto;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.LoanStatus;
import by.bntu.library.support.Fixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanServiceTest {

    private Fixture f;
    private long bookId;
    private long readerId;

    @BeforeEach
    void setUp() {
        f = new Fixture();
        bookId = f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 2)).id();
        readerId = f.readers.create(Fixture.readerRequest("20260001")).id();
    }

    @Test
    void issueDecrementsStockAndSetsDefaultDueDate() {
        LoanDto loan = f.loans.issue(new IssueRequest(bookId, readerId, 0), 1);
        assertEquals(LoanStatus.ISSUED, loan.status());
        assertEquals(LocalDate.of(2026, 11, 28).plusDays(14), loan.dueDate());
        assertEquals(1, f.books.get(bookId).availableCopies());
    }

    @Test
    void issueFailsWhenNoCopiesLeft() {
        long second = f.readers.create(Fixture.readerRequest("20260002")).id();
        long third = f.readers.create(Fixture.readerRequest("20260003")).id();
        f.loans.issue(new IssueRequest(bookId, readerId, 7), 1);
        f.loans.issue(new IssueRequest(bookId, second, 7), 1);
        assertThrows(BusinessRuleException.class, () -> f.loans.issue(new IssueRequest(bookId, third, 7), 1));
        assertEquals(0, f.books.get(bookId).availableCopies());
    }

    @Test
    void sameBookCannotBeIssuedTwiceToOneReader() {
        f.loans.issue(new IssueRequest(bookId, readerId, 7), 1);
        assertThrows(BusinessRuleException.class, () -> f.loans.issue(new IssueRequest(bookId, readerId, 7), 1));
    }

    @Test
    void activeLoansLimitIsEnforced() {
        long b2 = f.books.create(Fixture.bookRequest("978-985-001-074-2", 3)).id();
        long b3 = f.books.create(Fixture.bookRequest("978-985-001-111-4", 3)).id();
        f.loans.issue(new IssueRequest(bookId, readerId, 7), 1);
        f.loans.issue(new IssueRequest(b2, readerId, 7), 1);
        assertThrows(BusinessRuleException.class, () -> f.loans.issue(new IssueRequest(b3, readerId, 7), 1));
    }

    @Test
    void readerWithOverdueBookCannotBorrow() {
        long b2 = f.books.create(Fixture.bookRequest("978-985-001-074-2", 3)).id();
        f.loans.issue(new IssueRequest(bookId, readerId, 3), 1);
        f.clock.advanceDays(5);
        assertThrows(BusinessRuleException.class, () -> f.loans.issue(new IssueRequest(b2, readerId, 7), 1));
    }

    @Test
    void issueValidatesInput() {
        assertThrows(ValidationException.class, () -> f.loans.issue(new IssueRequest(bookId, readerId, 99), 1));
        assertThrows(ValidationException.class, () -> f.loans.issue(new IssueRequest(0, readerId, 7), 1));
        assertThrows(EntityNotFoundException.class, () -> f.loans.issue(new IssueRequest(999, readerId, 7), 1));
        assertThrows(EntityNotFoundException.class, () -> f.loans.issue(new IssueRequest(bookId, 999, 7), 1));
    }

    @Test
    void returnOnTimeHasNoFineAndRestoresStock() {
        LoanDto loan = f.loans.issue(new IssueRequest(bookId, readerId, 7), 1);
        LoanDto returned = f.loans.returnBook(loan.id());
        assertEquals(LoanStatus.RETURNED, returned.status());
        assertEquals(new BigDecimal("0.00"), returned.fine());
        assertEquals(2, f.books.get(bookId).availableCopies());
    }

    @Test
    void lateReturnChargesFinePerOverdueDay() {
        LoanDto loan = f.loans.issue(new IssueRequest(bookId, readerId, 7), 1);
        f.clock.advanceDays(12);
        LoanDto returned = f.loans.returnBook(loan.id());
        assertEquals(new BigDecimal("0.50"), returned.fine());
    }

    @Test
    void returnTwiceIsRejected() {
        LoanDto loan = f.loans.issue(new IssueRequest(bookId, readerId, 7), 1);
        f.loans.returnBook(loan.id());
        assertThrows(BusinessRuleException.class, () -> f.loans.returnBook(loan.id()));
        assertEquals(2, f.books.get(bookId).availableCopies());
    }

    @Test
    void refreshOverdueMarksExpiredLoans() {
        f.loans.issue(new IssueRequest(bookId, readerId, 3), 1);
        f.clock.advanceDays(4);
        assertEquals(1, f.loans.refreshOverdue());
        assertEquals(0, f.loans.refreshOverdue());
    }

    @Test
    void activeExpiredLoanIsShownAsOverdueWithCurrentFine() {
        LoanDto loan = f.loans.issue(new IssueRequest(bookId, readerId, 3), 1);
        f.clock.advanceDays(6);
        LoanDto view = f.loans.get(loan.id());
        assertEquals(LoanStatus.OVERDUE, view.status());
        assertEquals(3L, view.overdueDays());
        assertEquals(new BigDecimal("0.30"), view.currentFine());
    }
}
