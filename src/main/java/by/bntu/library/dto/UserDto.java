package by.bntu.library.dto;

import by.bntu.library.model.UserRole;

import java.time.LocalDate;

public record UserDto(long id, String username, UserRole role, LocalDate createdAt) {
}
