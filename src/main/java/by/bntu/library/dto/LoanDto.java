package by.bntu.library.dto;

import by.bntu.library.model.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Запись журнала выдачи для отображения. Поля overdueDays и currentFine
 * вычисляются сервисным слоем на момент запроса.
 */
public record LoanDto(long id, long bookId, String bookTitle, long readerId, String readerName,
                      String cardNumber, LocalDate issueDate, LocalDate dueDate,
                      LocalDate returnDate, LoanStatus status, BigDecimal fine,
                      long overdueDays, BigDecimal currentFine) {

    public LoanDto withOverdue(LoanStatus newStatus, long days, BigDecimal newCurrentFine) {
        return new LoanDto(id, bookId, bookTitle, readerId, readerName, cardNumber, issueDate,
                dueDate, returnDate, newStatus, fine, days, newCurrentFine);
    }
}
