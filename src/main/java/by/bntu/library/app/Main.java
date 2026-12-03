package by.bntu.library.app;

import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Точка входа приложения «Учёт книг в библиотеке». */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load(Path.of("config.properties"));
        LoggingConfigurator.configure(Path.of(config.get("log.dir")));
        Logger log = Logger.getLogger(Main.class.getName());
        try {
            ApplicationContext context = new ApplicationContext(config);
            Runtime.getRuntime().addShutdownHook(new Thread(context::shutdown, "shutdown-hook"));
            context.start();
        } catch (RuntimeException e) {
            log.log(Level.SEVERE, "Не удалось запустить приложение", e);
            throw e;
        }
    }
}
