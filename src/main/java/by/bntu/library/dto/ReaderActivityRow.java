package by.bntu.library.dto;

import java.math.BigDecimal;

public record ReaderActivityRow(long readerId, String fullName, String cardNumber, String studentGroup,
                                long totalLoans, long activeLoans, BigDecimal totalFines) {
}
