package by.bntu.library.service;

import by.bntu.library.dto.LoginRequest;

public interface AuthService {

    /** Проверяет учётные данные и возвращает токен новой сессии. */
    String login(LoginRequest request);

    Session authenticate(String token);

    void logout(String token);
}
