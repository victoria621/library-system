package by.bntu.library.service;

import by.bntu.library.exception.AccessDeniedException;
import by.bntu.library.model.Permission;
import by.bntu.library.model.UserRole;

import java.time.Instant;

/** Сессия аутентифицированного пользователя. Передаётся как параметр, а не хранится глобально. */
public record Session(String token, long userId, String username, UserRole role, Instant expiresAt) {

    /** Проверка права доступа на уровне Java-кода. */
    public void require(Permission permission) {
        if (!role.has(permission)) {
            throw new AccessDeniedException("Недостаточно прав для выполнения операции");
        }
    }
}
