package by.bntu.library.service.impl;

import by.bntu.library.dao.UserDao;
import by.bntu.library.dto.LoginRequest;
import by.bntu.library.exception.AuthenticationException;
import by.bntu.library.model.User;
import by.bntu.library.service.AuthService;
import by.bntu.library.service.PasswordHasher;
import by.bntu.library.service.Session;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public final class AuthServiceImpl implements AuthService {

    private static final Logger LOG = Logger.getLogger(AuthServiceImpl.class.getName());
    private static final String BAD_CREDENTIALS = "Неверный логин или пароль";

    private final UserDao userDao;
    private final PasswordHasher hasher;
    private final Clock clock;
    private final Duration ttl;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public AuthServiceImpl(UserDao userDao, PasswordHasher hasher, Clock clock, Duration ttl) {
        this.userDao = userDao;
        this.hasher = hasher;
        this.clock = clock;
        this.ttl = ttl;
    }

    @Override
    public String login(LoginRequest request) {
        if (request == null || request.username() == null || request.password() == null
                || request.username().isBlank() || request.password().isEmpty()) {
            throw new AuthenticationException(BAD_CREDENTIALS);
        }
        User user = userDao.findByUsername(request.username().trim())
                .orElseThrow(() -> new AuthenticationException(BAD_CREDENTIALS));
        if (!hasher.matches(request.password(), user.salt(), user.passwordHash())) {
            LOG.warning("Неудачная попытка входа: " + user.username());
            throw new AuthenticationException(BAD_CREDENTIALS);
        }
        String token = newToken();
        sessions.put(token, new Session(token, user.id(), user.username(), user.role(),
                Instant.now(clock).plus(ttl)));
        LOG.info("Вход в систему: " + user.username() + " (" + user.role() + ")");
        return token;
    }

    @Override
    public Session authenticate(String token) {
        if (token == null || token.isBlank()) {
            throw new AuthenticationException("Требуется вход в систему");
        }
        Session session = sessions.get(token);
        if (session == null) {
            throw new AuthenticationException("Требуется вход в систему");
        }
        if (session.expiresAt().isBefore(Instant.now(clock))) {
            sessions.remove(token);
            throw new AuthenticationException("Сессия истекла, выполните вход повторно");
        }
        return session;
    }

    @Override
    public void logout(String token) {
        if (token != null) {
            Session removed = sessions.remove(token);
            if (removed != null) {
                LOG.info("Выход из системы: " + removed.username());
            }
        }
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
