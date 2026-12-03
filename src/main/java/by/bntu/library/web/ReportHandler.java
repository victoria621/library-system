package by.bntu.library.web;

import by.bntu.library.model.Permission;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.ReportService;
import by.bntu.library.service.Session;

import java.io.IOException;

/** /api/reports: аналитика и экспорт в CSV. */
final class ReportHandler extends ApiHandler {

    private final ReportService reportService;

    ReportHandler(AuthService authService, JsonSupport json, ReportService reportService) {
        super(authService, json, "/api/reports");
        this.reportService = reportService;
    }

    @Override
    protected void route(RequestContext ctx) throws IOException {
        Session session = session(ctx);
        if (!"GET".equals(ctx.method())) {
            throw methodNotAllowed();
        }
        if (ctx.segmentCount() != 1) {
            throw notFound();
        }
        session.require(Permission.VIEW);
        String report = ctx.segment(0);
        int days = ctx.intParam("days", 365);
        int limit = ctx.intParam("limit", 10);
        int minLoans = ctx.intParam("min", 1);
        if ("csv".equalsIgnoreCase(ctx.param("format"))) {
            session.require(Permission.EXPORT_REPORTS);
            ctx.sendCsv("report-" + report + ".csv", reportService.exportCsv(report, days, limit, minLoans));
            return;
        }
        switch (report) {
            case "dashboard" -> ctx.sendJson(200, reportService.dashboard());
            case "popular" -> ctx.sendJson(200, reportService.popularBooks(days, limit));
            case "overdue" -> ctx.sendJson(200, reportService.overdue());
            case "readers" -> ctx.sendJson(200, reportService.readerActivity(minLoans));
            default -> throw notFound();
        }
    }
}
