package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.ReportDao;
import by.bntu.library.dto.DashboardStats;
import by.bntu.library.dto.OverdueRow;
import by.bntu.library.dto.PopularBookRow;
import by.bntu.library.dto.ReaderActivityRow;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public final class JdbcReportDao extends JdbcSupport implements ReportDao {

    public JdbcReportDao(ConnectionFactory factory) {
        super(factory);
    }

    public JdbcReportDao(Connection connection) {
        super(connection);
    }

    @Override
    public List<PopularBookRow> popularBooks(LocalDate since, int limit) {
        return queryList("SELECT b.id, b.title, a.full_name, COUNT(l.id) AS loans_count "
                        + "FROM books b JOIN authors a ON a.id = b.author_id JOIN loans l ON l.book_id = b.id "
                        + "WHERE l.issue_date >= ? "
                        + "GROUP BY b.id, b.title, a.full_name "
                        + "ORDER BY loans_count DESC, b.title ASC FETCH FIRST ? ROWS ONLY",
                rs -> new PopularBookRow(rs.getLong("id"), rs.getString("title"),
                        rs.getString("full_name"), rs.getLong("loans_count")),
                since, limit);
    }

    @Override
    public List<OverdueRow> overdueLoans(LocalDate today) {
        return queryList("SELECT l.id, b.title, r.full_name, r.card_number, r.phone, l.due_date "
                        + "FROM loans l JOIN books b ON b.id = l.book_id JOIN readers r ON r.id = l.reader_id "
                        + "WHERE l.status <> 'RETURNED' AND l.due_date < ? "
                        + "ORDER BY l.due_date ASC, l.id ASC",
                rs -> new OverdueRow(rs.getLong("id"), rs.getString("title"), rs.getString("full_name"),
                        rs.getString("card_number"), rs.getString("phone"), readDate(rs, "due_date"),
                        0L, BigDecimal.ZERO),
                today);
    }

    @Override
    public List<ReaderActivityRow> readerActivity(int minLoans) {
        return queryList("SELECT r.id, r.full_name, r.card_number, r.student_group, "
                        + "COUNT(l.id) AS total_loans, "
                        + "SUM(CASE WHEN l.status <> 'RETURNED' THEN 1 ELSE 0 END) AS active_loans, "
                        + "COALESCE(SUM(l.fine), 0) AS total_fines "
                        + "FROM readers r JOIN loans l ON l.reader_id = r.id "
                        + "GROUP BY r.id, r.full_name, r.card_number, r.student_group "
                        + "HAVING COUNT(l.id) >= ? "
                        + "ORDER BY total_loans DESC, r.full_name ASC",
                rs -> new ReaderActivityRow(rs.getLong("id"), rs.getString("full_name"),
                        rs.getString("card_number"), rs.getString("student_group"),
                        rs.getLong("total_loans"), rs.getLong("active_loans"), rs.getBigDecimal("total_fines")),
                minLoans);
    }

    @Override
    public DashboardStats dashboard() {
        long titles = queryLong("SELECT COUNT(*) FROM books");
        long totalCopies = queryLong("SELECT COALESCE(SUM(total_copies), 0) FROM books");
        long availableCopies = queryLong("SELECT COALESCE(SUM(available_copies), 0) FROM books");
        long active = queryLong("SELECT COUNT(*) FROM loans WHERE status <> 'RETURNED'");
        long overdue = queryLong("SELECT COUNT(*) FROM loans WHERE status = 'OVERDUE'");
        long readers = queryLong("SELECT COUNT(*) FROM readers");
        return new DashboardStats(titles, totalCopies, availableCopies, active, overdue, readers);
    }
}
