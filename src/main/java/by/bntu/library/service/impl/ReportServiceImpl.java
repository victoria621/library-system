package by.bntu.library.service.impl;

import by.bntu.library.dao.ReportDao;
import by.bntu.library.dto.DashboardStats;
import by.bntu.library.dto.OverdueRow;
import by.bntu.library.dto.PopularBookRow;
import by.bntu.library.dto.ReaderActivityRow;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.export.CsvExporter;
import by.bntu.library.service.FineCalculator;
import by.bntu.library.service.ReportService;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public final class ReportServiceImpl implements ReportService {

    private final ReportDao reportDao;
    private final FineCalculator fineCalculator;
    private final CsvExporter csvExporter;
    private final Clock clock;

    public ReportServiceImpl(ReportDao reportDao, FineCalculator fineCalculator,
                             CsvExporter csvExporter, Clock clock) {
        this.reportDao = reportDao;
        this.fineCalculator = fineCalculator;
        this.csvExporter = csvExporter;
        this.clock = clock;
    }

    @Override
    public DashboardStats dashboard() {
        return reportDao.dashboard();
    }

    @Override
    public List<PopularBookRow> popularBooks(int days, int limit) {
        int safeDays = days <= 0 ? 365 : Math.min(days, 3650);
        int safeLimit = limit <= 0 ? 10 : Math.min(limit, 100);
        return reportDao.popularBooks(LocalDate.now(clock).minusDays(safeDays), safeLimit);
    }

    @Override
    public List<OverdueRow> overdue() {
        LocalDate today = LocalDate.now(clock);
        return reportDao.overdueLoans(today).stream()
                .map(row -> new OverdueRow(row.loanId(), row.bookTitle(), row.readerName(), row.cardNumber(),
                        row.phone(), row.dueDate(), fineCalculator.overdueDays(row.dueDate(), today),
                        fineCalculator.calculate(row.dueDate(), today)))
                .toList();
    }

    @Override
    public List<ReaderActivityRow> readerActivity(int minLoans) {
        return reportDao.readerActivity(Math.max(1, minLoans));
    }

    @Override
    public byte[] exportCsv(String reportName, int days, int limit, int minLoans) {
        return switch (reportName == null ? "" : reportName) {
            case "popular" -> csvExporter.export(
                    List.of("Название", "Автор", "Выдач"),
                    popularBooks(days, limit).stream()
                            .map(r -> List.of(r.title(), r.authorName(), String.valueOf(r.loansCount()))).toList());
            case "overdue" -> csvExporter.export(
                    List.of("Книга", "Читатель", "Билет", "Телефон", "Срок возврата", "Дней просрочки", "Штраф, BYN"),
                    overdue().stream().map(r -> List.of(r.bookTitle(), r.readerName(), r.cardNumber(), r.phone(),
                            r.dueDate().toString(), String.valueOf(r.overdueDays()),
                            r.estimatedFine().toPlainString())).toList());
            case "readers" -> csvExporter.export(
                    List.of("Читатель", "Билет", "Группа", "Всего выдач", "На руках", "Штрафы, BYN"),
                    readerActivity(minLoans).stream().map(r -> List.of(r.fullName(), r.cardNumber(),
                            r.studentGroup(), String.valueOf(r.totalLoans()), String.valueOf(r.activeLoans()),
                            r.totalFines().toPlainString())).toList());
            default -> throw new ValidationException("Неизвестный отчёт: " + reportName);
        };
    }
}
