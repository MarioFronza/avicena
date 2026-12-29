package br.udesc.ceavi.progii.avicena.domain.user;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import java.util.Set;

public class User extends AggregateRoot<UserID> {

    private final String username;
    private String passwordHash;
    private boolean active;
    private Set<Role> roles;

    private User(UserID id, String username, String passwordHash, boolean active, Set<Role> roles) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = active;
        this.roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    public static User newUser(String username, String passwordHash, Set<Role> roles) {
        return new User(UserID.unique(), username == null ? null : username.trim(), passwordHash, true, roles);
    }

    public static User with(UserID id, String username, String passwordHash, boolean active, Set<Role> roles) {
        return new User(id, username, passwordHash, active, roles);
    }

    public User update(Set<Role> roles, boolean active) {
        this.roles = roles == null ? Set.of() : Set.copyOf(roles);
        this.active = active;
        return this;
    }

    public User changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
        return this;
    }

    public boolean can(Role role) {
        return active && roles.contains(role);
    }

    @Override
    public void validate(ValidationHandler handler) {
        new UserValidator(this, handler).validate();
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isActive() {
        return active;
    }

    public Set<Role> getRoles() {
        return roles;
    }
}
