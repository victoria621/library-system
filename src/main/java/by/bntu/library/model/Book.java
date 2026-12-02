package by.bntu.library.model;

public record Book(long id, String isbn, String title, long authorId, String genre,
                   int publishYear, int totalCopies, int availableCopies) {
}
