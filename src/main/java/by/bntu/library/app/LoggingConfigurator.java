package by.bntu.library.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Настройка java.util.logging: запись в файл с ротацией (5 файлов по 1 МБ) и вывод в консоль. */
public final class LoggingConfigurator {

    private LoggingConfigurator() {
    }

    public static void configure(Path logDir) throws IOException {
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "%1$tF %1$tT %4$-7s %3$s - %5$s%6$s%n");
        Files.createDirectories(logDir);
        Logger root = Logger.getLogger("");
        for (Handler handler : root.getHandlers()) {
            root.removeHandler(handler);
        }
        FileHandler fileHandler = new FileHandler(logDir.resolve("library-%g.log").toString(),
                1_000_000, 5, true);
        fileHandler.setEncoding("UTF-8");
        fileHandler.setFormatter(new SimpleFormatter());
        fileHandler.setLevel(Level.INFO);
        ConsoleHandler console = new ConsoleHandler();
        console.setFormatter(new SimpleFormatter());
        console.setLevel(Level.INFO);
        root.addHandler(fileHandler);
        root.addHandler(console);
        root.setLevel(Level.INFO);
    }
}
