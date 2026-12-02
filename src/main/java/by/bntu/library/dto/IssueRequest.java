package by.bntu.library.dto;

/** Запрос на выдачу книги; days == 0 означает срок по умолчанию из конфигурации. */
public record IssueRequest(long bookId, long readerId, int days) {
}
