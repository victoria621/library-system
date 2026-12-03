package by.bntu.library.web;

import by.bntu.library.dto.UserRequest;
import by.bntu.library.model.Permission;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.Session;
import by.bntu.library.service.UserService;

import java.io.IOException;

/** /api/users: управление пользователями (только администратор). */
final class UserHandler extends ApiHandler {

    private final UserService userService;

    UserHandler(AuthService authService, JsonSupport json, UserService userService) {
        super(authService, json, "/api/users");
        this.userService = userService;
    }

    @Override
    protected void route(RequestContext ctx) throws IOException {
        Session session = session(ctx);
        session.require(Permission.MANAGE_USERS);
        if (ctx.segmentCount() == 0) {
            switch (ctx.method()) {
                case "GET" -> ctx.sendJson(200, userService.findAll());
                case "POST" -> ctx.sendJson(201, userService.create(ctx.body(UserRequest.class)));
                default -> throw methodNotAllowed();
            }
        } else if (ctx.segmentCount() == 1 && "DELETE".equals(ctx.method())) {
            userService.delete(ctx.idSegment(0), session.userId());
            ctx.sendNoContent();
        } else {
            throw notFound();
        }
    }
}
