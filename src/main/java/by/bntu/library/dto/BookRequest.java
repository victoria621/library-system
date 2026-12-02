package by.bntu.library.dto;

public record BookRequest(String isbn, String title, String authorName, String genre,
                          int publishYear, int totalCopies) {
}
