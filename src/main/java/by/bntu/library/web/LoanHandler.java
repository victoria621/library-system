package by.bntu.library.web;

import by.bntu.library.dto.IssueRequest;
import by.bntu.library.dto.LoanFilter;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.LoanStatus;
import by.bntu.library.model.Permission;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.LoanService;
import by.bntu.library.service.Session;

import java.io.IOException;

/** /api/loans: журнал выдачи, выдача и возврат книг. */
final class LoanHandler extends ApiHandler {

    private final LoanService loanService;

    LoanHandler(AuthService authService, JsonSupport json, LoanService loanService) {
        super(authService, json, "/api/loans");
        this.loanService = loanService;
    }

    @Override
    protected void route(RequestContext ctx) throws IOException {
        Session session = session(ctx);
        String method = ctx.method();
        if (ctx.segmentCount() == 0) {
            switch (method) {
                case "GET" -> {
                    session.require(Permission.VIEW);
                    LoanFilter filter = new LoanFilter(parseStatus(ctx.param("status")), ctx.longParam("readerId"),
                            ctx.longParam("bookId"), ctx.param("q"), ctx.dateParam("from"), ctx.dateParam("to"));
                    PageRequest page = new PageRequest(ctx.intParam("page", 1), ctx.intParam("size", 20),
                            ctx.param("sort"), "asc".equalsIgnoreCase(ctx.param("dir")));
                    ctx.sendJson(200, loanService.search(filter, page));
                }
                case "POST" -> {
                    session.require(Permission.ISSUE_RETURN);
                    ctx.sendJson(201, loanService.issue(ctx.body(IssueRequest.class), session.userId()));
                }
                default -> throw methodNotAllowed();
            }
            return;
        }
        long id = ctx.idSegment(0);
        if (ctx.segmentCount() == 1 && "GET".equals(method)) {
            session.require(Permission.VIEW);
            ctx.sendJson(200, loanService.get(id));
        } else if (ctx.segmentCount() == 2 && "return".equals(ctx.segment(1)) && "POST".equals(method)) {
            session.require(Permission.ISSUE_RETURN);
            ctx.sendJson(200, loanService.returnBook(id));
        } else {
            throw notFound();
        }
    }

    private static LoanStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LoanStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Неизвестный статус выдачи: " + value);
        }
    }
}
