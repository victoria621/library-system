package by.bntu.library.dao.jdbc;

import by.bntu.library.dao.AuthorDao;
import by.bntu.library.dao.BookDao;
import by.bntu.library.dao.DaoSession;
import by.bntu.library.dao.LoanDao;
import by.bntu.library.dao.ReaderDao;

import java.sql.Connection;

/** Набор JDBC-DAO, разделяющих одно соединение (одну транзакцию). */
final class JdbcDaoSession implements DaoSession {

    private final AuthorDao authors;
    private final BookDao books;
    private final ReaderDao readers;
    private final LoanDao loans;

    JdbcDaoSession(Connection connection) {
        this.authors = new JdbcAuthorDao(connection);
        this.books = new JdbcBookDao(connection);
        this.readers = new JdbcReaderDao(connection);
        this.loans = new JdbcLoanDao(connection);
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
