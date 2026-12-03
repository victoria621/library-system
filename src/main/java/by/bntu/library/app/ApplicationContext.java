package by.bntu.library.app;

import by.bntu.library.dao.BookDao;
import by.bntu.library.dao.LoanDao;
import by.bntu.library.dao.ReaderDao;
import by.bntu.library.dao.ReportDao;
import by.bntu.library.dao.TransactionManager;
import by.bntu.library.dao.UserDao;
import by.bntu.library.dao.jdbc.ConnectionFactory;
import by.bntu.library.dao.jdbc.JdbcBookDao;
import by.bntu.library.dao.jdbc.JdbcLoanDao;
import by.bntu.library.dao.jdbc.JdbcReaderDao;
import by.bntu.library.dao.jdbc.JdbcReportDao;
import by.bntu.library.dao.jdbc.JdbcTransactionManager;
import by.bntu.library.dao.jdbc.JdbcUserDao;
import by.bntu.library.dao.jdbc.SchemaInitializer;
import by.bntu.library.export.CsvExporter;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.BookService;
import by.bntu.library.service.FineCalculator;
import by.bntu.library.service.LoanPolicy;
import by.bntu.library.service.LoanService;
import by.bntu.library.service.PasswordHasher;
import by.bntu.library.service.ReaderService;
import by.bntu.library.service.ReportService;
import by.bntu.library.service.UserService;
import by.bntu.library.service.impl.AuthServiceImpl;
import by.bntu.library.service.impl.BookServiceImpl;
import by.bntu.library.service.impl.LoanServiceImpl;
import by.bntu.library.service.impl.ReaderServiceImpl;
import by.bntu.library.service.impl.ReportServiceImpl;
import by.bntu.library.service.impl.UserServiceImpl;
import by.bntu.library.web.JsonSupport;
import by.bntu.library.web.WebServer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.logging.Logger;

/**
 * Единая точка сборки приложения: вручную создаёт объекты и передаёт зависимости
 * через конструкторы (ручной DI), глобального изменяемого состояния нет.
 */
public final class ApplicationContext {

    private static final Logger LOG = Logger.getLogger(ApplicationContext.class.getName());

    private final ConnectionFactory connectionFactory;
    private final OverdueScheduler scheduler;
    private final WebServer webServer;

    public ApplicationContext(AppConfig config) throws IOException {
        Path dbFile = Path.of(config.get("db.file"));
        if (dbFile.toAbsolutePath().getParent() != null) {
            Files.createDirectories(dbFile.toAbsolutePath().getParent());
        }
        // DB_CLOSE_DELAY=-1: база остаётся открытой, пока работает приложение
        this.connectionFactory = new ConnectionFactory("jdbc:h2:file:" + dbFile.toAbsolutePath()
                + ";DB_CLOSE_DELAY=-1", config.get("db.user"), config.get("db.password"));

        Clock clock = Clock.systemDefaultZone();
        PasswordHasher hasher = new PasswordHasher(120_000);

        UserDao userDao = new JdbcUserDao(connectionFactory);
        BookDao bookDao = new JdbcBookDao(connectionFactory);
        ReaderDao readerDao = new JdbcReaderDao(connectionFactory);
        LoanDao loanDao = new JdbcLoanDao(connectionFactory);
        ReportDao reportDao = new JdbcReportDao(connectionFactory);
        TransactionManager transactions = new JdbcTransactionManager(connectionFactory);

        LoanPolicy policy = new LoanPolicy(config.getInt("loan.default.days"), config.getInt("loan.max.days"),
                config.getInt("loan.max.active"), config.getDecimal("fine.per.day"));
        FineCalculator fineCalculator = new FineCalculator(policy.finePerDay());

        UserService userService = new UserServiceImpl(userDao, hasher, clock);
        AuthService authService = new AuthServiceImpl(userDao, hasher, clock,
                Duration.ofMinutes(config.getInt("session.ttl.minutes")));
        BookService bookService = new BookServiceImpl(bookDao, loanDao, transactions, clock);
        ReaderService readerService = new ReaderServiceImpl(readerDao, loanDao, clock);
        LoanService loanService = new LoanServiceImpl(loanDao, transactions, clock, policy, fineCalculator);
        ReportService reportService = new ReportServiceImpl(reportDao, fineCalculator, new CsvExporter(), clock);

        initializeDatabase(userService, config);

        this.scheduler = new OverdueScheduler(loanService, config.getInt("overdue.check.minutes"));
        this.webServer = new WebServer(config.getInt("server.port"), config.getInt("server.threads"),
                config.getInt("session.ttl.minutes") * 60L, new JsonSupport(), authService, bookService,
                readerService, loanService, reportService, userService);
    }

    private void initializeDatabase(UserService userService, AppConfig config) {
        SchemaInitializer initializer = new SchemaInitializer(connectionFactory);
        if (initializer.createSchemaIfAbsent()) {
            userService.seedDefaultUsers(config.get("seed.admin.password"), config.get("seed.librarian.password"));
            initializer.loadSampleData();
        }
    }

    public void start() {
        scheduler.start();
        webServer.start();
    }

    /** Graceful shutdown: сервер, пул потоков, планировщик и база данных. */
    public void shutdown() {
        LOG.info("Остановка приложения...");
        webServer.stop();
        scheduler.stop();
        connectionFactory.shutdownDatabase();
    }
}
