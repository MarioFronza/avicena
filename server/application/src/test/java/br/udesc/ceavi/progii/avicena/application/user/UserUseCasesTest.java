package br.udesc.ceavi.progii.avicena.application.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryUserGateway;
import br.udesc.ceavi.progii.avicena.application.support.PlainPasswordHasher;
import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserCommand;
import br.udesc.ceavi.progii.avicena.application.user.create.DefaultCreateUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.delete.DefaultDeleteUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.retrieve.list.DefaultListUsersUseCase;
import br.udesc.ceavi.progii.avicena.application.user.retrieve.list.UserListOutput;
import br.udesc.ceavi.progii.avicena.application.user.setup.check.DefaultCheckSetupUseCase;
import br.udesc.ceavi.progii.avicena.application.user.setup.create.CreateAdministratorCommand;
import br.udesc.ceavi.progii.avicena.application.user.setup.create.DefaultCreateAdministratorUseCase;
import br.udesc.ceavi.progii.avicena.application.user.update.DefaultUpdateUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.update.UpdateUserCommand;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UserUseCasesTest {

    private final InMemoryUserGateway users = new InMemoryUserGateway();
    private final PlainPasswordHasher hasher = new PlainPasswordHasher();
    private final DefaultCreateUserUseCase create = new DefaultCreateUserUseCase(users, hasher);

    @Test
    void createStoresTheHashOfThePassword() {
        var output = create.execute(new CreateUserCommand("ana", "secret123", Set.of(Role.DOCTOR)));

        User user = users.findById(output.id()).orElseThrow();
        assertEquals("hashed:secret123", user.getPasswordHash());
        assertEquals(Set.of(Role.DOCTOR), user.getRoles());
    }

    @Test
    void createRejectsAShortPasswordATakenUsernameAndNoRole() {
        create.execute(new CreateUserCommand("ana", "secret123", Set.of(Role.DOCTOR)));

        NotificationException exception = assertThrows(
                NotificationException.class, () -> create.execute(new CreateUserCommand("ana", "short", Set.of())));

        assertEquals(
                List.of(
                        new Error("password", "must have at least 8 characters"),
                        new Error("roles", "must have at least one role"),
                        new Error("username", "is already taken")),
                exception.getErrors());
    }

    @Test
    void updateChangesRolesStatusAndPasswordWhenGiven() {
        var id = create.execute(new CreateUserCommand("ana", "secret123", Set.of(Role.DOCTOR)))
                .id();
        var update = new DefaultUpdateUserUseCase(users, hasher);

        update.execute(new UpdateUserCommand(id, Set.of(Role.NURSE), false, ""));
        assertEquals("hashed:secret123", users.findById(id).orElseThrow().getPasswordHash());

        update.execute(new UpdateUserCommand(id, Set.of(Role.NURSE), false, "another123"));
        User user = users.findById(id).orElseThrow();
        assertEquals("hashed:another123", user.getPasswordHash());
        assertEquals(Set.of(Role.NURSE), user.getRoles());
        assertFalse(user.isActive());
    }

    @Test
    void listAndDeleteUsers() {
        var id = create.execute(new CreateUserCommand("ana", "secret123", Set.of(Role.DOCTOR)))
                .id();

        assertEquals(
                List.of(new UserListOutput(id, "ana", Set.of(Role.DOCTOR), true)),
                new DefaultListUsersUseCase(users)
                        .execute(new SearchQuery(0, 10, "an"))
                        .items());

        new DefaultDeleteUserUseCase(users).execute(id);
        assertTrue(users.all().isEmpty());
    }

    @Test
    void setupCreatesTheFirstAdministratorOnlyOnce() {
        var check = new DefaultCheckSetupUseCase(users);
        var setup = new DefaultCreateAdministratorUseCase(users, create);
        assertTrue(check.execute());

        var id = setup.execute(new CreateAdministratorCommand("admin", "secret123"))
                .id();

        assertEquals(Set.of(Role.ADMIN), users.findById(id).orElseThrow().getRoles());
        assertFalse(check.execute());
        DomainException exception = assertThrows(
                DomainException.class, () -> setup.execute(new CreateAdministratorCommand("other", "secret123")));
        assertEquals("Avicena is already set up", exception.getMessage());
    }
}
