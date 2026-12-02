package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.ReaderDao;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.dto.ReaderFilter;
import by.bntu.library.model.Reader;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

public final class JdbcReaderDao extends JdbcSupport implements ReaderDao {

    public JdbcReaderDao(ConnectionFactory factory) {
        super(factory);
    }

    public JdbcReaderDao(Connection connection) {
        super(connection);
    }

    private static final String COLUMNS = "r.id, r.full_name, r.card_number, r.student_group, r.phone, r.registered_at";
    private static final String FROM = "readers r";
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "name", "r.full_name",
            "card", "r.card_number",
            "group", "r.student_group",
            "registered", "r.registered_at");

    private static Reader map(ResultSet rs) throws SQLException {
        return new Reader(rs.getLong("id"), rs.getString("full_name"), rs.getString("card_number"),
                rs.getString("student_group"), rs.getString("phone"), readDate(rs, "registered_at"));
    }

    @Override
    public long insert(Reader reader) {
        return insertReturningId("INSERT INTO readers (full_name, card_number, student_group, phone, registered_at) "
                        + "VALUES (?, ?, ?, ?, ?)",
                reader.fullName(), reader.cardNumber(), reader.studentGroup(), reader.phone(), reader.registeredAt());
    }

    @Override
    public void update(Reader reader) {
        update("UPDATE readers SET full_name = ?, card_number = ?, student_group = ?, phone = ? WHERE id = ?",
                reader.fullName(), reader.cardNumber(), reader.studentGroup(), reader.phone(), reader.id());
    }

    @Override
    public boolean delete(long id) {
        return update("DELETE FROM readers WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Reader> findById(long id) {
        return queryOne("SELECT " + COLUMNS + " FROM " + FROM + " WHERE r.id = ?", JdbcReaderDao::map, id);
    }

    @Override
    public boolean existsByCardNumber(String cardNumber, long excludeId) {
        return queryLong("SELECT COUNT(*) FROM readers WHERE card_number = ? AND id <> ?",
                cardNumber, excludeId) > 0;
    }

    @Override
    public Page<Reader> search(ReaderFilter filter, PageRequest pageRequest) {
        QueryBuilder builder = new QueryBuilder(COLUMNS, FROM);
        if (filter.query() != null && !filter.query().isBlank()) {
            String pattern = QueryBuilder.containsPattern(filter.query());
            builder.where("(LOWER(r.full_name) LIKE ? ESCAPE '\\' OR r.card_number LIKE ? ESCAPE '\\' "
                    + "OR r.phone LIKE ? ESCAPE '\\')", pattern, pattern, pattern);
        }
        if (filter.studentGroup() != null && !filter.studentGroup().isBlank()) {
            builder.where("r.student_group = ?", filter.studentGroup());
        }
        builder.orderBy(SORT_COLUMNS, pageRequest.sortBy(), pageRequest.ascending(), "name", "r.id")
                .paginate(pageRequest);
        return search(builder, pageRequest, JdbcReaderDao::map);
    }
}
