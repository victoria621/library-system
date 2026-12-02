package by.bntu.library.service;

import java.math.BigDecimal;

/** Настраиваемые правила выдачи книг. */
public record LoanPolicy(int defaultDays, int maxDays, int maxActiveLoans, BigDecimal finePerDay) {
}
