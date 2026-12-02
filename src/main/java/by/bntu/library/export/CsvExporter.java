package by.bntu.library.export;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Формирует CSV в кодировке UTF-8 с маркером BOM и разделителем «;»,
 * чтобы файл корректно открывался в Microsoft Excel.
 */
public final class CsvExporter {

    private static final byte[] BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
    private static final String SEPARATOR = ";";

    public byte[] export(List<String> headers, List<List<String>> rows) {
        StringBuilder text = new StringBuilder();
        text.append(line(headers));
        for (List<String> row : rows) {
            text.append(line(row));
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(BOM);
        out.writeBytes(text.toString().getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    private String line(List<String> cells) {
        return cells.stream().map(CsvExporter::escape).collect(Collectors.joining(SEPARATOR)) + "\r\n";
    }

    private static String escape(String value) {
        String safe = value == null ? "" : value;
        // Защита от CSV-инъекций в Excel: ячейки, начинающиеся с формулы, экранируются апострофом
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0 && !safe.matches("[+-]?\\d[\\d.,]*")) {
            safe = "'" + safe;
        }
        if (safe.contains(SEPARATOR) || safe.contains("\"") || safe.contains("\n") || safe.contains("\r")) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }
}
