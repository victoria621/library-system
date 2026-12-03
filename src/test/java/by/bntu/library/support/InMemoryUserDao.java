package by.bntu.library.support;

import by.bntu.library.dao.UserDao;
import by.bntu.library.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryUserDao implements UserDao {

    final Map<Long, User> data = new HashMap<>();
    private long sequence = 0;

    @Override
    public long insert(User user) {
        long id = ++sequence;
        data.put(id, user.withId(id));
        return id;
    }

    @Override
    public Optional<User> findById(long id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return data.values().stream().filter(u -> u.username().equals(username)).findFirst();
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(data.values());
    }

    @Override
    public boolean delete(long id) {
        return data.remove(id) != null;
    }

    @Override
    public long count() {
        return data.size();
    }

    @Override
    public long countByRole(String role) {
        return data.values().stream().filter(u -> u.role().name().equals(role)).count();
    }
}
