package by.bntu.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Loan(long id, long bookId, long readerId, Long issuedBy, LocalDate issueDate,
                   LocalDate dueDate, LocalDate returnDate, LoanStatus status, BigDecimal fine) {


    /** Возвращает копию записи, закрытую датой возврата и начисленным штрафом. */
    public Loan returned(LocalDate date, BigDecimal newFine) {
        status.requireTransitionTo(LoanStatus.RETURNED);
        return new Loan(id, bookId, readerId, issuedBy, issueDate, dueDate, date,
                LoanStatus.RETURNED, newFine);
    }
}
