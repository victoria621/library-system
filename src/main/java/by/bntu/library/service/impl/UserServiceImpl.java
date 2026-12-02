package by.bntu.library.service.impl;

import by.bntu.library.dao.UserDao;
import by.bntu.library.dto.UserDto;
import by.bntu.library.dto.UserRequest;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.model.User;
import by.bntu.library.model.UserRole;
import by.bntu.library.service.PasswordHasher;
import by.bntu.library.service.UserService;
import by.bntu.library.service.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

public final class UserServiceImpl implements UserService {

    private static final Logger LOG = Logger.getLogger(UserServiceImpl.class.getName());

    private final UserDao userDao;
    private final PasswordHasher hasher;
    private final Clock clock;

    public UserServiceImpl(UserDao userDao, PasswordHasher hasher, Clock clock) {
        this.userDao = userDao;
        this.hasher = hasher;
        this.clock = clock;
    }

    @Override
    public List<UserDto> findAll() {
        return userDao.findAll().stream().map(UserServiceImpl::toDto).toList();
    }

    @Override
    public UserDto create(UserRequest request) {
        if (request == null) {
            throw new by.bntu.library.exception.ValidationException("Пустой запрос");
        }
        new Validator()
                .notBlank("Логин", request.username(), 30)
                .matches("Логин", request.username(), Validator.USERNAME,
                        "3-30 символов: латиница, цифры, «_», «.», «-»")
                .check(request.role() != null, "Роль пользователя обязательна")
                .check(Validator.isStrongPassword(request.password()),
                        "Пароль должен содержать не менее 8 символов, буквы и цифры")
                .throwIfInvalid();
        String username = request.username().trim();
        if (userDao.findByUsername(username).isPresent()) {
            throw new BusinessRuleException("Пользователь с логином «" + username + "» уже существует");
        }
        return toDto(insert(username, request.password(), request.role()));
    }

    @Override
    public void delete(long id, long actorId) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        if (id == actorId) {
            throw new BusinessRuleException("Нельзя удалить собственную учётную запись");
        }
        if (user.role() == UserRole.ADMIN && userDao.countByRole(UserRole.ADMIN.name()) <= 1) {
            throw new BusinessRuleException("Нельзя удалить последнего администратора");
        }
        userDao.delete(id);
        LOG.info("Удалён пользователь: " + user.username());
    }

    @Override
    public void seedDefaultUsers(String adminPassword, String librarianPassword) {
        if (userDao.count() > 0) {
            return;
        }
        insert("admin", adminPassword, UserRole.ADMIN);
        insert("librarian", librarianPassword, UserRole.LIBRARIAN);
        LOG.info("Созданы начальные пользователи: admin, librarian");
    }

    private User insert(String username, String password, UserRole role) {
        String salt = hasher.generateSalt();
        User user = new User(0, username, hasher.hash(password, salt), salt, role, LocalDate.now(clock));
        return user.withId(userDao.insert(user));
    }

    private static UserDto toDto(User user) {
        return new UserDto(user.id(), user.username(), user.role(), user.createdAt());
    }
}
