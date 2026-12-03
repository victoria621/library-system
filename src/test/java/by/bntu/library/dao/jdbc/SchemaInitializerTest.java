package by.bntu.library.dao.jdbc;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SchemaInitializerTest {

    @Test
    void splitsStatementsAndSkipsComments() {
        String script = "-- comment\nCREATE TABLE a (id INT);\n\n-- another\nINSERT INTO a VALUES (1),\n(2);\n";
        List<String> statements = SchemaInitializer.parse(script);
        assertEquals(2, statements.size());
        assertEquals("CREATE TABLE a (id INT)", statements.get(0));
        assertEquals("INSERT INTO a VALUES (1),\n(2)", statements.get(1));
    }
}
