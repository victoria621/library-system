package by.bntu.library.dto;

import by.bntu.library.model.LoanStatus;

import java.time.LocalDate;

/** Критерии фильтрации журнала выдачи. */
public record LoanFilter(LoanStatus status, Long readerId, Long bookId, String query,
                         LocalDate issuedFrom, LocalDate issuedTo) {
}
