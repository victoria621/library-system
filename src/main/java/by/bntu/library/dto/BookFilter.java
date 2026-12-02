package by.bntu.library.dto;

/** Критерии поиска книг: строка поиска (название/автор/ISBN), жанр, наличие. */
public record BookFilter(String query, String genre, boolean onlyAvailable) {
}
