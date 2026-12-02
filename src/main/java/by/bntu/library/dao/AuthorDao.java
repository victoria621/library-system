package by.bntu.library.dao;

import by.bntu.library.model.Author;

import java.util.Optional;

public interface AuthorDao {

    Optional<Author> findByName(String fullName);

    /** Добавляет автора и возвращает сгенерированный идентификатор. */
    long insert(String fullName);
}
