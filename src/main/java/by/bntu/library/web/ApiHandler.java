package by.bntu.library.web;

import by.bntu.library.exception.AccessDeniedException;
import by.bntu.library.exception.AuthenticationException;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.DataAccessException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.Session;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Базовый контроллер REST API: разбирает запрос, вызывает {@link #route} и преобразует
 * исключения предметной области в HTTP-статусы и понятные пользователю сообщения.
 */
abstract class ApiHandler implements HttpHandler {

    static final String SESSION_COOKIE = "LIB_SESSION";
    private static final Logger LOG = Logger.getLogger(ApiHandler.class.getName());

    private final AuthService authService;
    private final JsonSupport json;
    private final String basePath;

    protected ApiHandler(AuthService authService, JsonSupport json, String basePath) {
        this.authService = authService;
        this.json = json;
        this.basePath = basePath;
    }

    record ErrorBody(String error, List<String> details) {
    }

    protected abstract void route(RequestContext ctx) throws IOException;

    @Override
    public final void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            RequestContext ctx = new RequestContext(exchange, json, basePath);
            try {
                route(ctx);
            } catch (ValidationException e) {
                ctx.sendJson(400, new ErrorBody(e.getMessage(), e.getErrors()));
            } catch (AuthenticationException e) {
                ctx.sendJson(401, new ErrorBody(e.getMessage(), List.of()));
            } catch (AccessDeniedException e) {
                ctx.sendJson(403, new ErrorBody(e.getMessage(), List.of()));
            } catch (EntityNotFoundException e) {
                ctx.sendJson(404, new ErrorBody(e.getMessage(), List.of()));
            } catch (BusinessRuleException e) {
                ctx.sendJson(409, new ErrorBody(e.getMessage(), List.of()));
            } catch (ApiException e) {
                ctx.sendJson(e.status(), new ErrorBody(e.getMessage(), List.of()));
            } catch (DataAccessException e) {
                LOG.log(Level.SEVERE, "Ошибка доступа к данным при обработке запроса", e);
                ctx.sendJson(500, new ErrorBody("Внутренняя ошибка при работе с базой данных", List.of()));
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Непредвиденная ошибка при обработке запроса", e);
                ctx.sendJson(500, new ErrorBody("Внутренняя ошибка сервера", List.of()));
            }
        }
    }

    protected Session session(RequestContext ctx) {
        return authService.authenticate(ctx.cookie(SESSION_COOKIE));
    }

    protected static ApiException notFound() {
        return new ApiException(404, "Ресурс не найден");
    }

    protected static ApiException methodNotAllowed() {
        return new ApiException(405, "Метод не поддерживается");
    }
}
