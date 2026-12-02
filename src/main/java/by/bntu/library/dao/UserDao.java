package by.bntu.library.dao;

import by.bntu.library.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    long insert(User user);

    Optional<User> findById(long id);

    Optional<User> findByUsername(String username);

    List<User> findAll();

    boolean delete(long id);

    long count();

    long countByRole(String role);
}
