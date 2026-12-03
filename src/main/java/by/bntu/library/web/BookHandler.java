package by.bntu.library.web;

import by.bntu.library.dto.BookFilter;
import by.bntu.library.dto.BookRequest;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Permission;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.BookService;
import by.bntu.library.service.Session;

import java.io.IOException;

/** /api/books: каталог книг. */
final class BookHandler extends ApiHandler {

    private final BookService bookService;

    BookHandler(AuthService authService, JsonSupport json, BookService bookService) {
        super(authService, json, "/api/books");
        this.bookService = bookService;
    }

    @Override
    protected void route(RequestContext ctx) throws IOException {
        Session session = session(ctx);
        String method = ctx.method();
        if (ctx.segmentCount() == 0) {
            switch (method) {
                case "GET" -> {
                    session.require(Permission.VIEW);
                    BookFilter filter = new BookFilter(ctx.param("q"), ctx.param("genre"), ctx.boolParam("available"));
                    PageRequest page = new PageRequest(ctx.intParam("page", 1), ctx.intParam("size", 20),
                            ctx.param("sort"), !"desc".equalsIgnoreCase(ctx.param("dir")));
                    ctx.sendJson(200, bookService.search(filter, page));
                }
                case "POST" -> {
                    session.require(Permission.MANAGE_BOOKS);
                    ctx.sendJson(201, bookService.create(ctx.body(BookRequest.class)));
                }
                default -> throw methodNotAllowed();
            }
            return;
        }
        if (ctx.segmentCount() == 1 && "genres".equals(ctx.segment(0)) && "GET".equals(method)) {
            session.require(Permission.VIEW);
            ctx.sendJson(200, bookService.genres());
            return;
        }
        if (ctx.segmentCount() != 1) {
            throw notFound();
        }
        long id = ctx.idSegment(0);
        switch (method) {
            case "GET" -> {
                session.require(Permission.VIEW);
                ctx.sendJson(200, bookService.get(id));
            }
            case "PUT" -> {
                session.require(Permission.MANAGE_BOOKS);
                ctx.sendJson(200, bookService.update(id, ctx.body(BookRequest.class)));
            }
            case "DELETE" -> {
                session.require(Permission.DELETE_ENTITIES);
                bookService.delete(id);
                ctx.sendNoContent();
            }
            default -> throw methodNotAllowed();
        }
    }
}
