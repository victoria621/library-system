package by.bntu.library.dao;

/** Набор DAO, привязанных к одной транзакции. */
public interface DaoSession {

    AuthorDao authors();

    BookDao books();

    ReaderDao readers();

    LoanDao loans();
}
