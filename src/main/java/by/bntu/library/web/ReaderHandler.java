package by.bntu.library.web;

import by.bntu.library.dto.PageRequest;
import by.bntu.library.dto.ReaderFilter;
import by.bntu.library.dto.ReaderRequest;
import by.bntu.library.model.Permission;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.ReaderService;
import by.bntu.library.service.Session;

import java.io.IOException;

/** /api/readers: картотека читателей. */
final class ReaderHandler extends ApiHandler {

    private final ReaderService readerService;

    ReaderHandler(AuthService authService, JsonSupport json, ReaderService readerService) {
        super(authService, json, "/api/readers");
        this.readerService = readerService;
    }

    @Override
    protected void route(RequestContext ctx) throws IOException {
        Session session = session(ctx);
        String method = ctx.method();
        if (ctx.segmentCount() == 0) {
            switch (method) {
                case "GET" -> {
                    session.require(Permission.VIEW);
                    ReaderFilter filter = new ReaderFilter(ctx.param("q"), ctx.param("group"));
                    PageRequest page = new PageRequest(ctx.intParam("page", 1), ctx.intParam("size", 20),
                            ctx.param("sort"), !"desc".equalsIgnoreCase(ctx.param("dir")));
                    ctx.sendJson(200, readerService.search(filter, page));
                }
                case "POST" -> {
                    session.require(Permission.MANAGE_READERS);
                    ctx.sendJson(201, readerService.create(ctx.body(ReaderRequest.class)));
                }
                default -> throw methodNotAllowed();
            }
            return;
        }
        if (ctx.segmentCount() != 1) {
            throw notFound();
        }
        long id = ctx.idSegment(0);
        switch (method) {
            case "GET" -> {
                session.require(Permission.VIEW);
                ctx.sendJson(200, readerService.get(id));
            }
            case "PUT" -> {
                session.require(Permission.MANAGE_READERS);
                ctx.sendJson(200, readerService.update(id, ctx.body(ReaderRequest.class)));
            }
            case "DELETE" -> {
                session.require(Permission.DELETE_ENTITIES);
                readerService.delete(id);
                ctx.sendNoContent();
            }
            default -> throw methodNotAllowed();
        }
    }
}
