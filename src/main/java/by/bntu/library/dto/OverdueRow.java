package by.bntu.library.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OverdueRow(long loanId, String bookTitle, String readerName, String cardNumber,
                         String phone, LocalDate dueDate, long overdueDays, BigDecimal estimatedFine) {
}
