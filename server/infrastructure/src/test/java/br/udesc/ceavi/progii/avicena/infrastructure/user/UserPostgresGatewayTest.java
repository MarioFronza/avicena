package br.udesc.ceavi.progii.avicena.infrastructure.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@IntegrationTest
class UserPostgresGatewayTest {

    private final UserPostgresGateway users = new UserPostgresGateway(TestDatabase.dsl());

    @Test
    void createKeepsTheUserAndRoles() {
        User user = users.create(User.newUser("ana", "hash", Set.of(Role.DOCTOR, Role.ADMIN)));

        assertSame(user, users.findById(user.getId()).orElseThrow());
        assertSame(user, users.findByUsername("ana").orElseThrow());
        assertTrue(users.existsAny());
    }

    @Test
    void usernamesAreUnique() {
        users.create(User.newUser("ana", "hash", Set.of(Role.DOCTOR)));

        NotificationException exception = assertThrows(
                NotificationException.class, () -> users.create(User.newUser("ana", "hash", Set.of(Role.NURSE))));

        assertEquals(List.of(new Error("username", "is already taken")), exception.getErrors());
    }

    @Test
    void updateReplacesRolesStatusAndPassword() {
        User user = users.create(User.newUser("ana", "hash", Set.of(Role.DOCTOR)));

        users.update(user.update(Set.of(Role.NURSE, Role.RECEPTIONIST), false).changePassword("new"));

        assertSame(user, users.findById(user.getId()).orElseThrow());
        assertThrows(NotFoundException.class, () -> users.update(User.newUser("bob", "x", Set.of(Role.NURSE))));
    }

    @Test
    void findAllPagesByUsername() {
        users.create(User.newUser("carla", "hash", Set.of(Role.NURSE)));
        User ana = users.create(User.newUser("ana", "hash", Set.of(Role.DOCTOR)));

        var page = users.findAll(new SearchQuery(0, 1, ""));

        assertEquals(2, page.total());
        assertEquals(List.of(ana), page.items());
        assertEquals(1, users.findAll(new SearchQuery(0, 10, "CAR")).total());
    }

    @Test
    void deleteRemovesTheUserAndRoles() {
        User user = users.create(User.newUser("ana", "hash", Set.of(Role.DOCTOR)));

        users.deleteById(user.getId());

        assertTrue(users.findById(user.getId()).isEmpty());
        assertFalse(users.existsAny());
    }

    private static void assertSame(User expected, User actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUsername(), actual.getUsername());
        assertEquals(expected.getPasswordHash(), actual.getPasswordHash());
        assertEquals(expected.isActive(), actual.isActive());
        assertEquals(expected.getRoles(), actual.getRoles());
    }
}
