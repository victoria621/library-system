package by.bntu.library.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FineCalculatorTest {

    private final FineCalculator calculator = new FineCalculator(new BigDecimal("0.10"));
    private final LocalDate due = LocalDate.of(2026, 11, 10);

    @Test
    void noFineWhenReturnedOnTime() {
        assertEquals(new BigDecimal("0.00"), calculator.calculate(due, due));
        assertEquals(new BigDecimal("0.00"), calculator.calculate(due, due.minusDays(3)));
    }

    @Test
    void fineIsRatePerOverdueDay() {
        assertEquals(new BigDecimal("0.70"), calculator.calculate(due, due.plusDays(7)));
        assertEquals(7L, calculator.overdueDays(due, due.plusDays(7)));
    }

    @Test
    void fineKeepsTwoDecimalPlaces() {
        FineCalculator c = new FineCalculator(new BigDecimal("0.333"));
        assertEquals(new BigDecimal("0.67"), c.calculate(due, due.plusDays(2)));
    }
}
