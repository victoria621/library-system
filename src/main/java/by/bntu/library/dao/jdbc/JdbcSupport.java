package by.bntu.library.dao.jdbc;

import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Общая инфраструктура JDBC для всех DAO: управление соединением, выполнение
 * параметризованных запросов и преобразование {@link SQLException}.
 * <p>
 * DAO может работать в двух режимах: автономном (соединение открывается на каждую операцию)
 * и в составе транзакции (используется переданное соединение, закрывает его менеджер транзакций).
 */
abstract class JdbcSupport {

    private static final Logger LOG = Logger.getLogger(JdbcSupport.class.getName());

    @FunctionalInterface
    interface SqlWork<T> {
        T apply(Connection connection) throws SQLException;
    }

    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet resultSet) throws SQLException;
    }

    private final ConnectionFactory factory;
    private final Connection shared;

    protected JdbcSupport(ConnectionFactory factory) {
        this.factory = factory;
        this.shared = null;
    }

    protected JdbcSupport(Connection shared) {
        this.factory = null;
        this.shared = shared;
    }

    protected <T> T execute(SqlWork<T> work) {
        try {
            if (shared != null) {
                return work.apply(shared);
            }
            try (Connection connection = factory.open()) {
                return work.apply(connection);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Ошибка выполнения SQL: " + e.getMessage(), e);
            throw new DataAccessException("Ошибка доступа к базе данных", e);
        }
    }

    /** Выполняет INSERT и возвращает сгенерированный первичный ключ. */
    protected long insertReturningId(String sql, Object... params) {
        return execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                QueryBuilder.bind(statement, nullSafe(params));
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getLong(1);
                    }
                    throw new SQLException("СУБД не вернула сгенерированный ключ");
                }
            }
        });
    }

    /** Выполняет INSERT/UPDATE/DELETE и возвращает число затронутых строк. */
    protected int update(String sql, Object... params) {
        return execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                QueryBuilder.bind(statement, nullSafe(params));
                return statement.executeUpdate();
            }
        });
    }

    protected <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        return execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                QueryBuilder.bind(statement, nullSafe(params));
                try (ResultSet rs = statement.executeQuery()) {
                    List<T> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(mapper.map(rs));
                    }
                    return result;
                }
            }
        });
    }

    protected <T> java.util.Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = queryList(sql, mapper, params);
        return rows.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(rows.get(0));
    }

    protected long queryLong(String sql, Object... params) {
        return execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                QueryBuilder.bind(statement, nullSafe(params));
                try (ResultSet rs = statement.executeQuery()) {
                    return rs.next() ? rs.getLong(1) : 0L;
                }
            }
        });
    }

    /** Выполняет запрос, собранный {@link QueryBuilder}, и возвращает страницу результатов. */
    protected <T> Page<T> search(QueryBuilder builder, PageRequest request, RowMapper<T> mapper) {
        return execute(connection -> {
            long total;
            try (PreparedStatement count = builder.prepareCount(connection);
                 ResultSet rs = count.executeQuery()) {
                total = rs.next() ? rs.getLong(1) : 0L;
            }
            List<T> items = new ArrayList<>();
            try (PreparedStatement select = builder.prepareSelect(connection);
                 ResultSet rs = select.executeQuery()) {
                while (rs.next()) {
                    items.add(mapper.map(rs));
                }
            }
            return new Page<>(items, total, request.page(), request.size());
        });
    }

    protected static LocalDate readDate(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, LocalDate.class);
    }

    private static List<Object> nullSafe(Object[] params) {
        List<Object> list = new ArrayList<>(params.length);
        for (Object param : params) {
            list.add(param);
        }
        return list;
    }
}
