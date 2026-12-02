package by.bntu.library.dto;

import java.util.List;
import java.util.function.Function;

/** Страница результатов поиска. */
public record Page<T>(List<T> items, long total, int page, int size) {

    public <R> Page<R> map(Function<T, R> mapper) {
        return new Page<>(items.stream().map(mapper).toList(), total, page, size);
    }
}
