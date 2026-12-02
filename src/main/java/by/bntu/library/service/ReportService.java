package by.bntu.library.service;

import by.bntu.library.dto.DashboardStats;
import by.bntu.library.dto.OverdueRow;
import by.bntu.library.dto.PopularBookRow;
import by.bntu.library.dto.ReaderActivityRow;

import java.util.List;

public interface ReportService {

    DashboardStats dashboard();

    List<PopularBookRow> popularBooks(int days, int limit);

    List<OverdueRow> overdue();

    List<ReaderActivityRow> readerActivity(int minLoans);

    /** Экспорт отчёта в CSV (UTF-8 с BOM, разделитель «;»). Имя отчёта: popular, overdue, readers. */
    byte[] exportCsv(String reportName, int days, int limit, int minLoans);
}
