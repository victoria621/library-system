package by.bntu.library.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Роли пользователей системы и набор прав каждой роли.
 */
public enum UserRole {
    ADMIN(EnumSet.allOf(Permission.class)),
    LIBRARIAN(EnumSet.of(Permission.VIEW, Permission.MANAGE_BOOKS, Permission.MANAGE_READERS,
            Permission.ISSUE_RETURN, Permission.EXPORT_REPORTS));

    private final Set<Permission> permissions;

    UserRole(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public boolean has(Permission permission) {
        return permissions.contains(permission);
    }
}
