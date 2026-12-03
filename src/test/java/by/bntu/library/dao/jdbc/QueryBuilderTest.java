package by.bntu.library.dao.jdbc;

import by.bntu.library.dto.PageRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryBuilderTest {

    private static final Map<String, String> SORT = Map.of("title", "b.title", "year", "b.publish_year");

    @Test
    void buildsWhereOrderAndPagination() {
        QueryBuilder qb = new QueryBuilder("b.id", "books b")
                .where("b.genre = ?", "Классика")
                .whereIf(true, "b.available_copies > 0")
                .orderBy(SORT, "year", false, "title", "b.id")
                .paginate(new PageRequest(2, 10, "year", false));
        assertEquals("SELECT b.id FROM books b WHERE b.genre = ? AND b.available_copies > 0 "
                + "ORDER BY b.publish_year DESC, b.id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY", qb.selectSql());
        assertEquals("SELECT COUNT(*) FROM books b WHERE b.genre = ? AND b.available_copies > 0", qb.countSql());
    }

    @Test
    void unknownSortKeyFallsBackToWhitelistedDefault() {
        QueryBuilder qb = new QueryBuilder("b.id", "books b")
                .orderBy(SORT, "title; DROP TABLE books", true, "title", "b.id");
        assertTrue(qb.selectSql().contains("ORDER BY b.title ASC"));
        assertFalse(qb.selectSql().contains("DROP"));
    }

    @Test
    void likePatternEscapesWildcards() {
        assertEquals("%100\\%\\_x%", QueryBuilder.containsPattern(" 100%_X "));
    }

    @Test
    void pageRequestNormalizesValues() {
        PageRequest request = new PageRequest(0, 100000, null, true);
        assertEquals(1, request.page());
        assertEquals(PageRequest.MAX_SIZE, request.size());
        assertEquals(0, request.offset());
        assertEquals(List.of(), List.of());
    }
}
