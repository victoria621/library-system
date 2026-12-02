package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.UserDao;
import by.bntu.library.model.User;
import by.bntu.library.model.UserRole;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class JdbcUserDao extends JdbcSupport implements UserDao {

    public JdbcUserDao(ConnectionFactory factory) {
        super(factory);
    }

    public JdbcUserDao(Connection connection) {
        super(connection);
    }

    private static final String COLUMNS = "id, username, password_hash, salt, role, created_at";

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("salt"), UserRole.valueOf(rs.getString("role")), readDate(rs, "created_at"));
    }

    @Override
    public long insert(User user) {
        return insertReturningId("INSERT INTO users (username, password_hash, salt, role, created_at) "
                        + "VALUES (?, ?, ?, ?, ?)",
                user.username(), user.passwordHash(), user.salt(), user.role().name(), user.createdAt());
    }

    @Override
    public Optional<User> findById(long id) {
        return queryOne("SELECT " + COLUMNS + " FROM users WHERE id = ?", JdbcUserDao::map, id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return queryOne("SELECT " + COLUMNS + " FROM users WHERE username = ?", JdbcUserDao::map, username);
    }

    @Override
    public List<User> findAll() {
        return queryList("SELECT " + COLUMNS + " FROM users ORDER BY username", JdbcUserDao::map);
    }

    @Override
    public boolean delete(long id) {
        return update("DELETE FROM users WHERE id = ?", id) > 0;
    }

    @Override
    public long count() {
        return queryLong("SELECT COUNT(*) FROM users");
    }

    @Override
    public long countByRole(String role) {
        return queryLong("SELECT COUNT(*) FROM users WHERE role = ?", role);
    }
}
