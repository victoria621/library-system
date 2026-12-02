package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.LoanDao;
import by.bntu.library.dto.LoanDto;
import by.bntu.library.dto.LoanFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Loan;
import by.bntu.library.model.LoanStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

public final class JdbcLoanDao extends JdbcSupport implements LoanDao {

    public JdbcLoanDao(ConnectionFactory factory) {
        super(factory);
    }

    public JdbcLoanDao(Connection connection) {
        super(connection);
    }

    private static final String DTO_COLUMNS = "l.id, l.book_id, b.title AS book_title, l.reader_id, "
            + "r.full_name AS reader_name, r.card_number, l.issue_date, l.due_date, l.return_date, "
            + "l.status, l.fine";
    private static final String DTO_FROM = "loans l JOIN books b ON b.id = l.book_id "
            + "JOIN readers r ON r.id = l.reader_id";
    private static final String ENTITY_SQL = "SELECT id, book_id, reader_id, issued_by, issue_date, due_date, "
            + "return_date, status, fine FROM loans WHERE id = ?";
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "issue", "l.issue_date",
            "due", "l.due_date",
            "book", "b.title",
            "reader", "r.full_name",
            "status", "l.status");

    private static Loan mapEntity(ResultSet rs) throws SQLException {
        long issuedBy = rs.getLong("issued_by");
        Long issuer = rs.wasNull() ? null : issuedBy;
        return new Loan(rs.getLong("id"), rs.getLong("book_id"), rs.getLong("reader_id"), issuer,
                readDate(rs, "issue_date"), readDate(rs, "due_date"), readDate(rs, "return_date"),
                LoanStatus.valueOf(rs.getString("status")), rs.getBigDecimal("fine"));
    }

    private static LoanDto mapDto(ResultSet rs) throws SQLException {
        BigDecimal fine = rs.getBigDecimal("fine");
        return new LoanDto(rs.getLong("id"), rs.getLong("book_id"), rs.getString("book_title"),
                rs.getLong("reader_id"), rs.getString("reader_name"), rs.getString("card_number"),
                readDate(rs, "issue_date"), readDate(rs, "due_date"), readDate(rs, "return_date"),
                LoanStatus.valueOf(rs.getString("status")), fine, 0L, fine);
    }

    @Override
    public long insert(Loan loan) {
        return insertReturningId("INSERT INTO loans (book_id, reader_id, issued_by, issue_date, due_date, "
                        + "return_date, status, fine) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                loan.bookId(), loan.readerId(), loan.issuedBy(), loan.issueDate(), loan.dueDate(),
                loan.returnDate(), loan.status().name(), loan.fine());
    }

    @Override
    public void update(Loan loan) {
        update("UPDATE loans SET return_date = ?, status = ?, fine = ? WHERE id = ?",
                loan.returnDate(), loan.status().name(), loan.fine(), loan.id());
    }

    @Override
    public Optional<Loan> findById(long id) {
        return queryOne(ENTITY_SQL, JdbcLoanDao::mapEntity, id);
    }

    @Override
    public Optional<LoanDto> findDtoById(long id) {
        return queryOne("SELECT " + DTO_COLUMNS + " FROM " + DTO_FROM + " WHERE l.id = ?",
                JdbcLoanDao::mapDto, id);
    }

    @Override
    public Page<LoanDto> search(LoanFilter filter, PageRequest pageRequest) {
        QueryBuilder builder = new QueryBuilder(DTO_COLUMNS, DTO_FROM);
        if (filter.status() != null) {
            builder.where("l.status = ?", filter.status().name());
        }
        if (filter.readerId() != null) {
            builder.where("l.reader_id = ?", filter.readerId());
        }
        if (filter.bookId() != null) {
            builder.where("l.book_id = ?", filter.bookId());
        }
        if (filter.query() != null && !filter.query().isBlank()) {
            String pattern = QueryBuilder.containsPattern(filter.query());
            builder.where("(LOWER(b.title) LIKE ? ESCAPE '\\' OR LOWER(r.full_name) LIKE ? ESCAPE '\\' "
                    + "OR r.card_number LIKE ? ESCAPE '\\')", pattern, pattern, pattern);
        }
        if (filter.issuedFrom() != null) {
            builder.where("l.issue_date >= ?", filter.issuedFrom());
        }
        if (filter.issuedTo() != null) {
            builder.where("l.issue_date <= ?", filter.issuedTo());
        }
        builder.orderBy(SORT_COLUMNS, pageRequest.sortBy(), pageRequest.ascending(), "issue", "l.id")
                .paginate(pageRequest);
        return search(builder, pageRequest, JdbcLoanDao::mapDto);
    }

    @Override
    public long countActiveByReader(long readerId) {
        return queryLong("SELECT COUNT(*) FROM loans WHERE reader_id = ? AND status <> 'RETURNED'", readerId);
    }

    @Override
    public long countOverdueByReader(long readerId, LocalDate today) {
        return queryLong("SELECT COUNT(*) FROM loans WHERE reader_id = ? "
                + "AND (status = 'OVERDUE' OR (status = 'ISSUED' AND due_date < ?))", readerId, today);
    }

    @Override
    public boolean existsActive(long readerId, long bookId) {
        return queryLong("SELECT COUNT(*) FROM loans WHERE reader_id = ? AND book_id = ? "
                + "AND status <> 'RETURNED'", readerId, bookId) > 0;
    }

    @Override
    public long countByBook(long bookId) {
        return queryLong("SELECT COUNT(*) FROM loans WHERE book_id = ?", bookId);
    }

    @Override
    public long countByReader(long readerId) {
        return queryLong("SELECT COUNT(*) FROM loans WHERE reader_id = ?", readerId);
    }

    @Override
    public int markOverdue(LocalDate today) {
        return update("UPDATE loans SET status = 'OVERDUE' WHERE status = 'ISSUED' AND due_date < ?", today);
    }
}
