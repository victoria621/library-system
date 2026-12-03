package by.bntu.library.support;

import by.bntu.library.dao.AuthorDao;
import by.bntu.library.model.Author;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryAuthorDao implements AuthorDao {

    final Map<Long, Author> data = new HashMap<>();
    private long sequence = 0;

    @Override
    public Optional<Author> findByName(String fullName) {
        return data.values().stream().filter(a -> a.fullName().equals(fullName)).findFirst();
    }

    @Override
    public long insert(String fullName) {
        long id = ++sequence;
        data.put(id, new Author(id, fullName));
        return id;
    }
}
