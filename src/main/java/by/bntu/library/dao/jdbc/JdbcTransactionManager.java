package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.DaoSession;
import by.bntu.library.dao.TransactionManager;
import by.bntu.library.exception.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ручное управление транзакциями JDBC: setAutoCommit(false) -> commit() / rollback(),
 * в блоке finally автокоммит восстанавливается.
 */
public final class JdbcTransactionManager implements TransactionManager {

    private static final Logger LOG = Logger.getLogger(JdbcTransactionManager.class.getName());

    private final ConnectionFactory factory;

    public JdbcTransactionManager(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public <T> T execute(Function<DaoSession, T> work) {
        try (Connection connection = factory.open()) {
            try {
                connection.setAutoCommit(false);
                T result = work.apply(new JdbcDaoSession(connection));
                connection.commit();
                return result;
            } catch (RuntimeException | SQLException e) {
                rollbackQuietly(connection);
                if (e instanceof RuntimeException runtime) {
                    throw runtime;
                }
                throw new DataAccessException("Ошибка фиксации транзакции", e);
            } finally {
                restoreAutoCommit(connection);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось открыть соединение с базой данных", e);
        }
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Не удалось откатить транзакцию", e);
        }
    }

    private static void restoreAutoCommit(Connection connection) {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Не удалось восстановить autoCommit", e);
        }
    }
}
