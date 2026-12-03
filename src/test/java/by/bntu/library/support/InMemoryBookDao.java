package by.bntu.library.support;

import by.bntu.library.dao.BookDao;
import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.BookFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Book;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBookDao implements BookDao {

    final Map<Long, Book> data = new HashMap<>();
    private final InMemoryAuthorDao authors;
    private long sequence = 0;

    public InMemoryBookDao(InMemoryAuthorDao authors) {
        this.authors = authors;
    }

    @Override
    public long insert(Book book) {
        long id = ++sequence;
        data.put(id, new Book(id, book.isbn(), book.title(), book.authorId(), book.genre(),
                book.publishYear(), book.totalCopies(), book.availableCopies()));
        return id;
    }

    @Override
    public void update(Book book) {
        data.put(book.id(), book);
    }

    @Override
    public boolean delete(long id) {
        return data.remove(id) != null;
    }

    @Override
    public Optional<BookDto> findById(long id) {
        return Optional.ofNullable(data.get(id)).map(this::toDto);
    }

    @Override
    public boolean existsByIsbn(String isbn, long excludeId) {
        return data.values().stream().anyMatch(b -> b.isbn().equals(isbn) && b.id() != excludeId);
    }

    @Override
    public Page<BookDto> search(BookFilter filter, PageRequest pageRequest) {
        List<BookDto> all = new ArrayList<>(data.values().stream().map(this::toDto)
                .sorted(Comparator.comparing(BookDto::title)).toList());
        return new Page<>(all, all.size(), pageRequest.page(), pageRequest.size());
    }

    @Override
    public List<String> findGenres() {
        return data.values().stream().map(Book::genre).distinct().sorted().toList();
    }

    @Override
    public boolean lockForUpdate(long id) {
        return data.containsKey(id);
    }

    @Override
    public boolean decrementAvailable(long id) {
        Book b = data.get(id);
        if (b == null || b.availableCopies() <= 0) {
            return false;
        }
        data.put(id, new Book(id, b.isbn(), b.title(), b.authorId(), b.genre(), b.publishYear(),
                b.totalCopies(), b.availableCopies() - 1));
        return true;
    }

    @Override
    public boolean incrementAvailable(long id) {
        Book b = data.get(id);
        if (b == null || b.availableCopies() >= b.totalCopies()) {
            return false;
        }
        data.put(id, new Book(id, b.isbn(), b.title(), b.authorId(), b.genre(), b.publishYear(),
                b.totalCopies(), b.availableCopies() + 1));
        return true;
    }

    private BookDto toDto(Book b) {
        String author = authors.data.containsKey(b.authorId()) ? authors.data.get(b.authorId()).fullName() : "?";
        return new BookDto(b.id(), b.isbn(), b.title(), b.authorId(), author, b.genre(), b.publishYear(),
                b.totalCopies(), b.availableCopies());
    }
}
