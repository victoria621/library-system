package by.bntu.library.web;

import by.bntu.library.dto.LoginRequest;
import by.bntu.library.model.UserRole;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.Session;

import java.io.IOException;

/** /api/auth: вход, выход и сведения о текущем пользователе. */
final class AuthHandler extends ApiHandler {

    private record Me(long userId, String username, UserRole role) {
    }

    private final AuthService authService;
    private final long cookieMaxAgeSeconds;

    AuthHandler(AuthService authService, JsonSupport json, long cookieMaxAgeSeconds) {
        super(authService, json, "/api/auth");
        this.authService = authService;
        this.cookieMaxAgeSeconds = cookieMaxAgeSeconds;
    }

    @Override
    protected void route(RequestContext ctx) throws IOException {
        if (ctx.segmentCount() != 1) {
            throw notFound();
        }
        switch (ctx.segment(0)) {
            case "login" -> {
                requireMethod(ctx, "POST");
                String token = authService.login(ctx.body(LoginRequest.class));
                ctx.setCookie(SESSION_COOKIE + "=" + token + "; Path=/; HttpOnly; SameSite=Strict; Max-Age="
                        + cookieMaxAgeSeconds);
                Session session = authService.authenticate(token);
                ctx.sendJson(200, new Me(session.userId(), session.username(), session.role()));
            }
            case "logout" -> {
                requireMethod(ctx, "POST");
                authService.logout(ctx.cookie(SESSION_COOKIE));
                ctx.setCookie(SESSION_COOKIE + "=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0");
                ctx.sendNoContent();
            }
            case "me" -> {
                requireMethod(ctx, "GET");
                Session session = session(ctx);
                ctx.sendJson(200, new Me(session.userId(), session.username(), session.role()));
            }
            default -> throw notFound();
        }
    }

    private static void requireMethod(RequestContext ctx, String method) {
        if (!method.equals(ctx.method())) {
            throw methodNotAllowed();
        }
    }
}
