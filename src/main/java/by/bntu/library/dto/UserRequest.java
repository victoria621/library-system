package by.bntu.library.dto;

import by.bntu.library.model.UserRole;

public record UserRequest(String username, String password, UserRole role) {
}
