package by.bntu.library.app;

import by.bntu.library.exception.LibraryException;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Конфигурация приложения: значения по умолчанию из ресурса default.properties
 * переопределяются внешним файлом config.properties (если он существует).
 */
public final class AppConfig {

    private final Properties properties = new Properties();

    private AppConfig() {
    }

    public static AppConfig load(Path externalFile) {
        AppConfig config = new AppConfig();
        try (InputStream in = AppConfig.class.getResourceAsStream("/default.properties")) {
            if (in == null) {
                throw new LibraryException("Не найден ресурс default.properties");
            }
            config.read(in);
            if (Files.isRegularFile(externalFile)) {
                try (InputStream external = Files.newInputStream(externalFile)) {
                    config.read(external);
                }
            }
        } catch (IOException e) {
            throw new LibraryException("Не удалось прочитать конфигурацию", e);
        }
        return config;
    }

    private void read(InputStream in) throws IOException {
        try (Reader reader = new java.io.InputStreamReader(in, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
    }

    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new LibraryException("Не задан параметр конфигурации: " + key);
        }
        return value.trim();
    }

    public int getInt(String key) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            throw new LibraryException("Параметр " + key + " должен быть целым числом", e);
        }
    }

    public BigDecimal getDecimal(String key) {
        try {
            return new BigDecimal(get(key));
        } catch (NumberFormatException e) {
            throw new LibraryException("Параметр " + key + " должен быть числом", e);
        }
    }
}
