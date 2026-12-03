package by.bntu.library.support;

import by.bntu.library.dao.ReaderDao;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.dto.ReaderFilter;
import by.bntu.library.model.Reader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryReaderDao implements ReaderDao {

    final Map<Long, Reader> data = new HashMap<>();
    private long sequence = 0;

    @Override
    public long insert(Reader reader) {
        long id = ++sequence;
        data.put(id, reader.withId(id));
        return id;
    }

    @Override
    public void update(Reader reader) {
        data.put(reader.id(), reader);
    }

    @Override
    public boolean delete(long id) {
        return data.remove(id) != null;
    }

    @Override
    public Optional<Reader> findById(long id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public boolean existsByCardNumber(String cardNumber, long excludeId) {
        return data.values().stream().anyMatch(r -> r.cardNumber().equals(cardNumber) && r.id() != excludeId);
    }

    @Override
    public Page<Reader> search(ReaderFilter filter, PageRequest pageRequest) {
        List<Reader> all = List.copyOf(data.values());
        return new Page<>(all, all.size(), pageRequest.page(), pageRequest.size());
    }
}
