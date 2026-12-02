package by.bntu.library.dao;

import by.bntu.library.dto.DashboardStats;
import by.bntu.library.dto.OverdueRow;
import by.bntu.library.dto.PopularBookRow;
import by.bntu.library.dto.ReaderActivityRow;

import java.time.LocalDate;
import java.util.List;

/** Аналитические запросы на основе агрегирующих SQL-выражений. */
public interface ReportDao {

    List<PopularBookRow> popularBooks(LocalDate since, int limit);

    /** Невозвращённые книги с истёкшим сроком; расчёт штрафа выполняет сервисный слой. */
    List<OverdueRow> overdueLoans(LocalDate today);

    List<ReaderActivityRow> readerActivity(int minLoans);

    DashboardStats dashboard();
}
