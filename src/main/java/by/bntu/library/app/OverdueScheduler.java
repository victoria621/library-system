package by.bntu.library.app;

import by.bntu.library.service.LoanService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Фоновая периодическая задача: перевод просроченных выдач в статус OVERDUE. */
public final class OverdueScheduler {

    private static final Logger LOG = Logger.getLogger(OverdueScheduler.class.getName());

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "overdue-checker");
        thread.setDaemon(true);
        return thread;
    });
    private final LoanService loanService;
    private final int periodMinutes;

    public OverdueScheduler(LoanService loanService, int periodMinutes) {
        this.loanService = loanService;
        this.periodMinutes = periodMinutes;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::runOnce, 0, periodMinutes, TimeUnit.MINUTES);
        LOG.info("Планировщик проверки просрочек запущен, период " + periodMinutes + " мин.");
    }

    private void runOnce() {
        try {
            loanService.refreshOverdue();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Ошибка фоновой проверки просрочек", e);
        }
    }

    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        LOG.info("Планировщик проверки просрочек остановлен");
    }
}
