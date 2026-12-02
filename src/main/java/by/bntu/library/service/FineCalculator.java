package by.bntu.library.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Автоматический расчёт штрафа за просрочку: число дней * ставка за день. */
public final class FineCalculator {

    private final BigDecimal ratePerDay;

    public FineCalculator(BigDecimal ratePerDay) {
        this.ratePerDay = ratePerDay;
    }

    /** Количество полных дней просрочки на дату {@code actual}; 0, если срок не нарушен. */
    public long overdueDays(LocalDate dueDate, LocalDate actual) {
        return Math.max(0L, ChronoUnit.DAYS.between(dueDate, actual));
    }

    public BigDecimal calculate(LocalDate dueDate, LocalDate actual) {
        return ratePerDay.multiply(BigDecimal.valueOf(overdueDays(dueDate, actual)))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
