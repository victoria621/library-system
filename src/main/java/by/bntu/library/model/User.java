package by.bntu.library.model;

import java.time.LocalDate;

public record User(long id, String username, String passwordHash, String salt,
                   UserRole role, LocalDate createdAt) {

    public User withId(long newId) {
        return new User(newId, username, passwordHash, salt, role, createdAt);
    }
}
