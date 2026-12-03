package by.bntu.library.web;

import by.bntu.library.service.AuthService;
import by.bntu.library.service.BookService;
import by.bntu.library.service.LoanService;
import by.bntu.library.service.ReaderService;
import by.bntu.library.service.ReportService;
import by.bntu.library.service.UserService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/** HTTP-сервер на базе com.sun.net.httpserver с фиксированным пулом потоков. */
public final class WebServer {

    private static final Logger LOG = Logger.getLogger(WebServer.class.getName());

    private final HttpServer server;
    private final ExecutorService executor;
    private final int port;

    public WebServer(int port, int threads, long sessionTtlSeconds, JsonSupport json, AuthService authService,
                     BookService bookService, ReaderService readerService, LoanService loanService,
                     ReportService reportService, UserService userService) throws IOException {
        this.port = port;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.executor = Executors.newFixedThreadPool(threads);
        server.createContext("/", new StaticHandler());
        server.createContext("/api/auth", new AuthHandler(authService, json, sessionTtlSeconds));
        server.createContext("/api/books", new BookHandler(authService, json, bookService));
        server.createContext("/api/readers", new ReaderHandler(authService, json, readerService));
        server.createContext("/api/loans", new LoanHandler(authService, json, loanService));
        server.createContext("/api/reports", new ReportHandler(authService, json, reportService));
        server.createContext("/api/users", new UserHandler(authService, json, userService));
        server.setExecutor(executor);
    }

    public void start() {
        server.start();
        LOG.info("Веб-сервер запущен: http://localhost:" + port + "/");
    }

    /** Корректная остановка сервера и пула потоков. */
    public void stop() {
        server.stop(1);
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        LOG.info("Веб-сервер остановлен");
    }
}
