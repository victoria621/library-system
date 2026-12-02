package by.bntu.library.dao;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Выполняет составные операции в одной транзакции: при успехе фиксирует изменения,
 * при любом исключении откатывает их.
 */
public interface TransactionManager {

    <T> T execute(Function<DaoSession, T> work);

    default void run(Consumer<DaoSession> work) {
        execute(session -> {
            work.accept(session);
            return null;
        });
    }
}
