package by.bntu.library.support;

import by.bntu.library.dao.AuthorDao;
import by.bntu.library.dao.BookDao;
import by.bntu.library.dao.DaoSession;
import by.bntu.library.dao.LoanDao;
import by.bntu.library.dao.ReaderDao;
import by.bntu.library.dao.TransactionManager;

import java.util.function.Function;

/** Набор ручных заглушек DAO и менеджер «транзакций» для модульных тестов сервисного слоя. */
public final class InMemoryStore implements TransactionManager, DaoSession {

    public final InMemoryAuthorDao authors = new InMemoryAuthorDao();
    public final InMemoryBookDao books = new InMemoryBookDao(authors);
    public final InMemoryReaderDao readers = new InMemoryReaderDao();
    public final InMemoryLoanDao loans = new InMemoryLoanDao(books, readers);
    public final InMemoryUserDao users = new InMemoryUserDao();

    @Override
    public <T> T execute(Function<DaoSession, T> work) {
        return work.apply(this);
    }

    @Override
    public AuthorDao authors() {
        return authors;
    }

    @Override
    public BookDao books() {
        return books;
    }

    @Override
    public ReaderDao readers() {
        return readers;
    }

    @Override
    public LoanDao loans() {
        return loans;
    }
}
