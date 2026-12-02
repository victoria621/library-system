package by.bntu.library.dao;

import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.dto.ReaderFilter;
import by.bntu.library.model.Reader;

import java.util.Optional;

public interface ReaderDao {

    long insert(Reader reader);

    void update(Reader reader);

    boolean delete(long id);

    Optional<Reader> findById(long id);

    boolean existsByCardNumber(String cardNumber, long excludeId);

    Page<Reader> search(ReaderFilter filter, PageRequest pageRequest);
}
