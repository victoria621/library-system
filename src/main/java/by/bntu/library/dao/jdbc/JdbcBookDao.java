package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.BookDao;
import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.BookFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Book;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class JdbcBookDao extends JdbcSupport implements BookDao {

    public JdbcBookDao(ConnectionFactory factory) {
        super(factory);
    }

    public JdbcBookDao(Connection connection) {
        super(connection);
    }

    private static final String COLUMNS = "b.id, b.isbn, b.title, b.author_id, a.full_name AS author_name, "
            + "b.genre, b.publish_year, b.total_copies, b.available_copies";
    private static final String FROM = "books b JOIN authors a ON a.id = b.author_id";
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "title", "b.title",
            "author", "a.full_name",
            "genre", "b.genre",
            "year", "b.publish_year",
            "available", "b.available_copies");

    private static BookDto map(ResultSet rs) throws SQLException {
        return new BookDto(rs.getLong("id"), rs.getString("isbn"), rs.getString("title"),
                rs.getLong("author_id"), rs.getString("author_name"), rs.getString("genre"),
                rs.getInt("publish_year"), rs.getInt("total_copies"), rs.getInt("available_copies"));
    }

    @Override
    public long insert(Book book) {
        return insertReturningId("INSERT INTO books (isbn, title, author_id, genre, publish_year, "
                        + "total_copies, available_copies) VALUES (?, ?, ?, ?, ?, ?, ?)",
                book.isbn(), book.title(), book.authorId(), book.genre(), book.publishYear(),
                book.totalCopies(), book.availableCopies());
    }

    @Override
    public void update(Book book) {
        update("UPDATE books SET isbn = ?, title = ?, author_id = ?, genre = ?, publish_year = ?, "
                        + "total_copies = ?, available_copies = ? WHERE id = ?",
                book.isbn(), book.title(), book.authorId(), book.genre(), book.publishYear(),
                book.totalCopies(), book.availableCopies(), book.id());
    }

    @Override
    public boolean delete(long id) {
        return update("DELETE FROM books WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<BookDto> findById(long id) {
        return queryOne("SELECT " + COLUMNS + " FROM " + FROM + " WHERE b.id = ?", JdbcBookDao::map, id);
    }

    @Override
    public boolean existsByIsbn(String isbn, long excludeId) {
        return queryLong("SELECT COUNT(*) FROM books WHERE isbn = ? AND id <> ?", isbn, excludeId) > 0;
    }

    @Override
    public Page<BookDto> search(BookFilter filter, PageRequest pageRequest) {
        QueryBuilder builder = new QueryBuilder(COLUMNS, FROM);
        if (filter.query() != null && !filter.query().isBlank()) {
            String pattern = QueryBuilder.containsPattern(filter.query());
            builder.where("(LOWER(b.title) LIKE ? ESCAPE '\\' OR LOWER(a.full_name) LIKE ? ESCAPE '\\' "
                    + "OR LOWER(b.isbn) LIKE ? ESCAPE '\\')", pattern, pattern, pattern);
        }
        if (filter.genre() != null && !filter.genre().isBlank()) {
            builder.where("b.genre = ?", filter.genre());
        }
        builder.whereIf(filter.onlyAvailable(), "b.available_copies > 0")
                .orderBy(SORT_COLUMNS, pageRequest.sortBy(), pageRequest.ascending(), "title", "b.id")
                .paginate(pageRequest);
        return search(builder, pageRequest, JdbcBookDao::map);
    }

    @Override
    public List<String> findGenres() {
        return queryList("SELECT DISTINCT genre FROM books ORDER BY genre", rs -> rs.getString(1));
    }

    @Override
    public boolean lockForUpdate(long id) {
        return !queryList("SELECT id FROM books WHERE id = ? FOR UPDATE", rs -> rs.getLong(1), id).isEmpty();
    }

    @Override
    public boolean decrementAvailable(long id) {
        return update("UPDATE books SET available_copies = available_copies - 1 "
                + "WHERE id = ? AND available_copies > 0", id) == 1;
    }

    @Override
    public boolean incrementAvailable(long id) {
        return update("UPDATE books SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies", id) == 1;
    }
}
