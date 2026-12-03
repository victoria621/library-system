package by.bntu.library.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Управляемые часы для детерминированных тестов с датами. */
public final class MutableClock extends Clock {

    private Instant instant;

    public MutableClock(LocalDate date) {
        this.instant = date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    public void advanceDays(long days) {
        instant = instant.plusSeconds(days * 86_400);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
