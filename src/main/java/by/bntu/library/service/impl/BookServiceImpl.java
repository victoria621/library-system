package by.bntu.library.service.impl;

import by.bntu.library.dao.BookDao;
import by.bntu.library.dao.LoanDao;
import by.bntu.library.dao.TransactionManager;
import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.BookFilter;
import by.bntu.library.dto.BookRequest;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.Author;
import by.bntu.library.model.Book;
import by.bntu.library.service.BookService;
import by.bntu.library.service.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

public final class BookServiceImpl implements BookService {

    private static final Logger LOG = Logger.getLogger(BookServiceImpl.class.getName());

    private final BookDao bookDao;
    private final LoanDao loanDao;
    private final TransactionManager transactions;
    private final Clock clock;

    public BookServiceImpl(BookDao bookDao, LoanDao loanDao, TransactionManager transactions, Clock clock) {
        this.bookDao = bookDao;
        this.loanDao = loanDao;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public Page<BookDto> search(BookFilter filter, PageRequest pageRequest) {
        return bookDao.search(filter, pageRequest);
    }

    @Override
    public BookDto get(long id) {
        return bookDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Книга не найдена"));
    }

    @Override
    public BookDto create(BookRequest request) {
        validate(request);
        String isbn = request.isbn().trim();
        if (bookDao.existsByIsbn(isbn, 0)) {
            throw new BusinessRuleException("Книга с ISBN " + isbn + " уже есть в каталоге");
        }
        long id = transactions.execute(session -> {
            long authorId = findOrCreateAuthor(session.authors(), request.authorName().trim());
            return session.books().insert(new Book(0, isbn, request.title().trim(), authorId,
                    request.genre().trim(), request.publishYear(), request.totalCopies(), request.totalCopies()));
        });
        LOG.info("Добавлена книга id=" + id + ": " + request.title().trim());
        return get(id);
    }

    @Override
    public BookDto update(long id, BookRequest request) {
        validate(request);
        String isbn = request.isbn().trim();
        if (bookDao.existsByIsbn(isbn, id)) {
            throw new BusinessRuleException("Другая книга с ISBN " + isbn + " уже есть в каталоге");
        }
        transactions.run(session -> {
            if (!session.books().lockForUpdate(id)) {
                throw new EntityNotFoundException("Книга не найдена");
            }
            BookDto current = session.books().findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Книга не найдена"));
            int onHands = current.totalCopies() - current.availableCopies();
            if (request.totalCopies() < onHands) {
                throw new BusinessRuleException("Общий тираж не может быть меньше числа книг на руках ("
                        + onHands + ")");
            }
            long authorId = findOrCreateAuthor(session.authors(), request.authorName().trim());
            session.books().update(new Book(id, isbn, request.title().trim(), authorId, request.genre().trim(),
                    request.publishYear(), request.totalCopies(), request.totalCopies() - onHands));
        });
        LOG.info("Изменена книга id=" + id);
        return get(id);
    }

    @Override
    public void delete(long id) {
        get(id);
        if (loanDao.countByBook(id) > 0) {
            throw new BusinessRuleException(
                    "Нельзя удалить книгу, по которой есть записи в журнале выдачи");
        }
        bookDao.delete(id);
        LOG.info("Удалена книга id=" + id);
    }

    @Override
    public List<String> genres() {
        return bookDao.findGenres();
    }

    private void validate(BookRequest request) {
        if (request == null) {
            throw new ValidationException("Пустой запрос");
        }
        int currentYear = LocalDate.now(clock).getYear();
        new Validator()
                .notBlank("ISBN", request.isbn(), 17)
                .check(request.isbn() == null || request.isbn().isBlank() || Validator.isValidIsbn13(request.isbn()),
                        "ISBN должен быть корректным ISBN-13 (13 цифр, верная контрольная цифра)")
                .notBlank("Название", request.title(), 200)
                .notBlank("Автор", request.authorName(), 150)
                .notBlank("Жанр", request.genre(), 60)
                .range("Год издания", request.publishYear(), 1450, currentYear)
                .range("Количество экземпляров", request.totalCopies(), 1, 1000)
                .throwIfInvalid();
    }

    private static long findOrCreateAuthor(by.bntu.library.dao.AuthorDao authors, String name) {
        return authors.findByName(name).map(Author::id).orElseGet(() -> authors.insert(name));
    }
}
