package by.bntu.library.web;

import by.bntu.library.exception.ValidationException;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Обёртка над HttpExchange: разбор пути, параметров, тела запроса и формирование ответа. */
final class RequestContext {

    private static final int MAX_BODY = 64 * 1024;

    private final HttpExchange exchange;
    private final JsonSupport json;
    private final List<String> segments = new ArrayList<>();
    private final Map<String, String> query = new HashMap<>();

    RequestContext(HttpExchange exchange, JsonSupport json, String basePath) {
        this.exchange = exchange;
        this.json = json;
        String path = exchange.getRequestURI().getPath();
        String rest = path.length() > basePath.length() ? path.substring(basePath.length()) : "";
        for (String part : rest.split("/")) {
            if (!part.isEmpty()) {
                segments.add(part);
            }
        }
        parseQuery(exchange.getRequestURI().getRawQuery());
    }

    String method() {
        return exchange.getRequestMethod();
    }

    int segmentCount() {
        return segments.size();
    }

    String segment(int index) {
        return segments.get(index);
    }

    long idSegment(int index) {
        try {
            return Long.parseLong(segments.get(index));
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный идентификатор");
        }
    }

    String param(String name) {
        return query.get(name);
    }

    int intParam(String name, int defaultValue) {
        String value = query.get(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Параметр «" + name + "» должен быть числом");
        }
    }

    Long longParam(String name) {
        String value = query.get(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Параметр «" + name + "» должен быть числом");
        }
    }

    LocalDate dateParam(String name) {
        String value = query.get(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException("Параметр «" + name + "» должен быть датой в формате ГГГГ-ММ-ДД");
        }
    }

    boolean boolParam(String name) {
        return "true".equalsIgnoreCase(query.get(name));
    }

    <T> T body(Class<T> type) throws IOException {
        byte[] bytes = exchange.getRequestBody().readNBytes(MAX_BODY + 1);
        if (bytes.length > MAX_BODY) {
            throw new ValidationException("Слишком большое тело запроса");
        }
        return json.fromJson(new String(bytes, StandardCharsets.UTF_8), type);
    }

    String cookie(String name) {
        List<String> headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) {
            return null;
        }
        for (String header : headers) {
            for (String pair : header.split(";")) {
                String[] kv = pair.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals(name)) {
                    return kv[1];
                }
            }
        }
        return null;
    }

    void setCookie(String value) {
        exchange.getResponseHeaders().add("Set-Cookie", value);
    }

    void sendJson(int status, Object body) throws IOException {
        send(status, "application/json; charset=UTF-8", json.toJson(body).getBytes(StandardCharsets.UTF_8));
    }

    void sendNoContent() throws IOException {
        exchange.sendResponseHeaders(204, -1);
    }

    void sendCsv(String fileName, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        send(200, "text/csv; charset=UTF-8", body);
    }

    void send(int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private void parseQuery(String raw) {
        if (raw == null || raw.isEmpty()) {
            return;
        }
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            query.put(key, value);
        }
    }
}
