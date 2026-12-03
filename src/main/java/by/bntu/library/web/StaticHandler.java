package by.bntu.library.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Отдаёт статический фронтенд (HTML/CSS/JS) из ресурсов classpath: /static. */
final class StaticHandler implements HttpHandler {

    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=UTF-8",
            "css", "text/css; charset=UTF-8",
            "js", "text/javascript; charset=UTF-8",
            "svg", "image/svg+xml",
            "ico", "image/x-icon");

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            if (!"GET".equals(exchange.getRequestMethod())) {
                respond(exchange, 405, "text/plain; charset=UTF-8", "Метод не поддерживается".getBytes(StandardCharsets.UTF_8));
                return;
            }
            if ("/".equals(path)) {
                path = "/index.html";
            }
            if (path.contains("..") || path.contains("\\")) {
                respond(exchange, 400, "text/plain; charset=UTF-8", "Некорректный путь".getBytes(StandardCharsets.UTF_8));
                return;
            }
            try (InputStream in = StaticHandler.class.getResourceAsStream("/static" + path)) {
                if (in == null) {
                    respond(exchange, 404, "text/plain; charset=UTF-8", "Файл не найден".getBytes(StandardCharsets.UTF_8));
                    return;
                }
                String ext = path.substring(path.lastIndexOf('.') + 1);
                respond(exchange, 200, TYPES.getOrDefault(ext, "application/octet-stream"), in.readAllBytes());
            }
        }
    }

    private static void respond(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }
}
