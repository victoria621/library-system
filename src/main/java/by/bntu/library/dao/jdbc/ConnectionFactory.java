package by.bntu.library.dao.jdbc;

import by.bntu.library.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Фабрика соединений с БД. Соединение открывается на каждую операцию
 * и закрывается вызывающим кодом через try-with-resources.
 */
public final class ConnectionFactory {

    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Корректно закрывает файловую базу H2 при остановке приложения. */
    public void shutdownDatabase() {
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            statement.execute("SHUTDOWN");
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось корректно закрыть базу данных", e);
        }
    }
}
