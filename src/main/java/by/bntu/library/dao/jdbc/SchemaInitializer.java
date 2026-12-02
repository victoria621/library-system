package by.bntu.library.dao.jdbc;

import by.bntu.library.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * «Чистый старт»: при запуске на пустой базе накатывает schema.sql и data.sql из ресурсов.
 */
public final class SchemaInitializer {

    private static final Logger LOG = Logger.getLogger(SchemaInitializer.class.getName());

    private final ConnectionFactory factory;

    public SchemaInitializer(ConnectionFactory factory) {
        this.factory = factory;
    }

    /** Создаёт таблицы, если их ещё нет. Возвращает true, если схема была создана при этом вызове. */
    public boolean createSchemaIfAbsent() {
        if (tableExists("USERS")) {
            LOG.info("Схема базы данных уже существует, инициализация пропущена");
            return false;
        }
        runScript("/schema.sql");
        LOG.info("Схема базы данных создана");
        return true;
    }

    public void loadSampleData() {
        runScript("/data.sql");
        LOG.info("Начальные тестовые данные загружены");
    }

    private boolean tableExists(String tableName) {
        try (Connection connection = factory.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                             + "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME = ?")) {
            statement.setString(1, tableName);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось проверить наличие таблиц", e);
        }
    }

    private void runScript(String resource) {
        List<String> statements = parse(readResource(resource));
        try (Connection connection = factory.open(); Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка выполнения скрипта " + resource, e);
        }
    }

    private String readResource(String resource) {
        try (InputStream in = SchemaInitializer.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new DataAccessException("Ресурс не найден: " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось прочитать ресурс " + resource, e);
        }
    }

    /** Разбивает SQL-скрипт на отдельные выражения, отбрасывая строки-комментарии. */
    static List<String> parse(String script) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : script.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        List<String> result = new ArrayList<>();
        for (String part : cleaned.toString().split(";\\s*\\n")) {
            String sql = part.trim();
            if (sql.endsWith(";")) {
                sql = sql.substring(0, sql.length() - 1).trim();
            }
            if (!sql.isEmpty()) {
                result.add(sql);
            }
        }
        return result;
    }
}
