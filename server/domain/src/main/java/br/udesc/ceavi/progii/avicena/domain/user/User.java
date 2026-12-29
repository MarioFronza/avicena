package br.udesc.ceavi.progii.avicena.domain.user;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.util.Set;

public record User(UserID id, String username, String passwordHash, boolean active, Set<Role> roles)
        implements AggregateRoot<UserID> {

    private static final int MAX_LENGTH = 255;
    private static final int MIN_PASSWORD_LENGTH = 8;

    public User {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    public static User newUser(String username, String passwordHash, Set<Role> roles) {
        return new User(UserID.unique(), username == null ? null : username.trim(), passwordHash, true, roles);
    }

    public static void validatePassword(String password, ValidationHandler handler) {
        Validator.on(handler)
                .check(
                        password != null && password.length() >= MIN_PASSWORD_LENGTH,
                        "password",
                        "must have at least " + MIN_PASSWORD_LENGTH + " characters");
    }

    public User update(Set<Role> roles, boolean active) {
        return new User(id, username, passwordHash, active, roles);
    }

    public User withPassword(String passwordHash) {
        return new User(id, username, passwordHash, active, roles);
    }

    public boolean can(Role role) {
        return active && roles.contains(role);
    }

    @Override
    public void validate(ValidationHandler handler) {
        Validator.on(handler)
                .notBlank("username", username, MAX_LENGTH)
                .check(
                        username == null || username.chars().noneMatch(Character::isWhitespace),
                        "username",
                        "must not contain spaces")
                .check(!roles.isEmpty(), "roles", "must have at least one role");
    }
}
