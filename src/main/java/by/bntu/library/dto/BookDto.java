package by.bntu.library.dto;

public record BookDto(long id, String isbn, String title, long authorId, String authorName,
                      String genre, int publishYear, int totalCopies, int availableCopies) {
}
