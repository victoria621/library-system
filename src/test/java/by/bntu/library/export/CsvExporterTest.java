package by.bntu.library.export;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExporterTest {

    private final CsvExporter exporter = new CsvExporter();

    @Test
    void startsWithUtf8Bom() {
        byte[] bytes = exporter.export(List.of("A"), List.of());
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);
    }

    @Test
    void usesSemicolonAndQuotesSpecialCells() {
        byte[] bytes = exporter.export(List.of("Название", "Автор"),
                List.of(List.of("Война; и мир", "Толстой \"Л.Н.\"")));
        String text = new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
        assertTrue(text.startsWith("Название;Автор\r\n"));
        assertTrue(text.contains("\"Война; и мир\";\"Толстой \"\"Л.Н.\"\"\""));
    }

    @Test
    void neutralizesSpreadsheetFormulas() {
        byte[] bytes = exporter.export(List.of("X"), List.of(List.of("=SUM(A1)")));
        String text = new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
        assertTrue(text.contains("'=SUM(A1)"));
    }
}
