package by.bntu.library.service;

import by.bntu.library.dto.UserDto;
import by.bntu.library.dto.UserRequest;

import java.util.List;

public interface UserService {

    List<UserDto> findAll();

    UserDto create(UserRequest request);

    void delete(long id, long actorId);

    /** Создаёт начальных пользователей, если таблица пользователей пуста. */
    void seedDefaultUsers(String adminPassword, String librarianPassword);
}
