package by.bntu.library.dao.jdbc;

import by.bntu.library.dto.PageRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Динамический конструктор параметризованных SELECT-запросов.
 * <ul>
 *     <li>значения условий передаются только через параметры PreparedStatement;</li>
 *     <li>колонка сортировки выбирается из белого списка;</li>
 *     <li>пагинация выполняется через OFFSET / FETCH NEXT (стандарт SQL).</li>
 * </ul>
 */
public final class QueryBuilder {

    private final String columns;
    private final String from;
    private final List<String> conditions = new ArrayList<>();
    private final List<Object> params = new ArrayList<>();
    private String orderBy = "";
    private boolean paged;
    private int limit;
    private int offset;

    public QueryBuilder(String columns, String from) {
        this.columns = columns;
        this.from = from;
    }

    /** Добавляет условие; число знаков «?» должно совпадать с числом значений. */
    public QueryBuilder where(String condition, Object... values) {
        conditions.add(condition);
        params.addAll(java.util.Arrays.asList(values));
        return this;
    }

    /** Добавляет условие только если flag == true. */
    public QueryBuilder whereIf(boolean flag, String condition, Object... values) {
        return flag ? where(condition, values) : this;
    }

    /**
     * Задаёт сортировку. Неизвестный ключ заменяется на defaultKey, поэтому
     * пользовательский ввод никогда не попадает в SQL напрямую.
     */
    public QueryBuilder orderBy(Map<String, String> allowed, String key, boolean ascending,
                                String defaultKey, String tieBreaker) {
        String column = allowed.getOrDefault(key == null ? "" : key, allowed.get(defaultKey));
        orderBy = " ORDER BY " + column + (ascending ? " ASC" : " DESC") + ", " + tieBreaker;
        return this;
    }

    public QueryBuilder paginate(PageRequest request) {
        paged = true;
        limit = request.size();
        offset = request.offset();
        return this;
    }

    public String selectSql() {
        return "SELECT " + columns + " FROM " + from + whereSql() + orderBy + (paged ? " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY" : "");
    }

    public String countSql() {
        return "SELECT COUNT(*) FROM " + from + whereSql();
    }

    public PreparedStatement prepareSelect(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(selectSql());
        List<Object> all = new ArrayList<>(params);
        if (paged) {
            all.add(offset);
            all.add(limit);
        }
        bind(statement, all);
        return statement;
    }

    public PreparedStatement prepareCount(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(countSql());
        bind(statement, params);
        return statement;
    }

    /** Шаблон для LIKE: экранирует служебные символы и приводит строку к нижнему регистру. */
    public static String containsPattern(String text) {
        String escaped = text.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    static void bind(PreparedStatement statement, List<Object> values) throws SQLException {
        int index = 1;
        for (Object value : values) {
            statement.setObject(index++, value);
        }
    }

    private String whereSql() {
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }
}
