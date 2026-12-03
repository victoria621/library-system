package by.bntu.library.service;

import by.bntu.library.dto.LoginRequest;
import by.bntu.library.dto.UserRequest;
import by.bntu.library.exception.AccessDeniedException;
import by.bntu.library.exception.AuthenticationException;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.Permission;
import by.bntu.library.model.UserRole;
import by.bntu.library.support.Fixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    private Fixture f;

    @BeforeEach
    void setUp() {
        f = new Fixture();
        f.users.seedDefaultUsers("Admin2026!", "Library2026!");
    }

    @Test
    void passwordsAreStoredHashedWithSalt() {
        var admin = f.store.users.findByUsername("admin").orElseThrow();
        assertNotEquals("Admin2026!", admin.passwordHash());
        assertNotEquals(admin.salt(), f.store.users.findByUsername("librarian").orElseThrow().salt());
    }

    @Test
    void loginCreatesSessionWithRole() {
        String token = f.auth.login(new LoginRequest("librarian", "Library2026!"));
        Session session = f.auth.authenticate(token);
        assertEquals(UserRole.LIBRARIAN, session.role());
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThrows(AuthenticationException.class, () -> f.auth.login(new LoginRequest("admin", "wrong")));
        assertThrows(AuthenticationException.class, () -> f.auth.login(new LoginRequest("nobody", "x")));
    }

    @Test
    void sessionExpiresAfterTtl() {
        String token = f.auth.login(new LoginRequest("admin", "Admin2026!"));
        f.clock.advanceDays(1);
        assertThrows(AuthenticationException.class, () -> f.auth.authenticate(token));
    }

    @Test
    void logoutInvalidatesSession() {
        String token = f.auth.login(new LoginRequest("admin", "Admin2026!"));
        f.auth.logout(token);
        assertThrows(AuthenticationException.class, () -> f.auth.authenticate(token));
    }

    @Test
    void librarianLacksAdminPermissions() {
        Session librarian = f.auth.authenticate(f.auth.login(new LoginRequest("librarian", "Library2026!")));
        librarian.require(Permission.ISSUE_RETURN);
        assertThrows(AccessDeniedException.class, () -> librarian.require(Permission.MANAGE_USERS));
        assertThrows(AccessDeniedException.class, () -> librarian.require(Permission.DELETE_ENTITIES));
    }

    @Test
    void userManagementRules() {
        assertThrows(ValidationException.class,
                () -> f.users.create(new UserRequest("ab", "weak", UserRole.LIBRARIAN)));
        assertThrows(BusinessRuleException.class,
                () -> f.users.create(new UserRequest("admin", "Strong123", UserRole.ADMIN)));
        long adminId = f.store.users.findByUsername("admin").orElseThrow().id();
        assertThrows(BusinessRuleException.class, () -> f.users.delete(adminId, adminId));
        long libId = f.store.users.findByUsername("librarian").orElseThrow().id();
        f.users.delete(libId, adminId);
        assertEquals(1, f.users.findAll().size());
    }
}
