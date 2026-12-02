package by.bntu.library.dao;

import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.BookFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookDao {

    long insert(Book book);

    void update(Book book);

    boolean delete(long id);

    Optional<BookDto> findById(long id);

    boolean existsByIsbn(String isbn, long excludeId);

    /** Поиск, фильтрация, сортировка и пагинация выполняются на уровне SQL. */
    Page<BookDto> search(BookFilter filter, PageRequest pageRequest);

    List<String> findGenres();

    /** Блокирует строку книги до конца транзакции (SELECT ... FOR UPDATE). */
    boolean lockForUpdate(long id);

    /** Атомарно уменьшает число доступных экземпляров; false, если свободных нет. */
    boolean decrementAvailable(long id);

    /** Атомарно увеличивает число доступных экземпляров; false, если превышен общий тираж. */
    boolean incrementAvailable(long id);
}
