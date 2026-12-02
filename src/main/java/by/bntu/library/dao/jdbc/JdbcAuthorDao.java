package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.AuthorDao;
import by.bntu.library.model.Author;

import java.sql.Connection;
import java.util.Optional;

public final class JdbcAuthorDao extends JdbcSupport implements AuthorDao {

    public JdbcAuthorDao(ConnectionFactory factory) {
        super(factory);
    }

    public JdbcAuthorDao(Connection connection) {
        super(connection);
    }

    @Override
    public Optional<Author> findByName(String fullName) {
        return queryOne("SELECT id, full_name FROM authors WHERE full_name = ?",
                rs -> new Author(rs.getLong("id"), rs.getString("full_name")), fullName);
    }

    @Override
    public long insert(String fullName) {
        return insertReturningId("INSERT INTO authors (full_name) VALUES (?)", fullName);
    }
}
