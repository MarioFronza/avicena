package br.udesc.ceavi.progii.avicena.domain.user;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void newUserIsValidAndActive() {
        User user = Fixtures.user(Role.ADMIN);

        assertEquals(List.of(), errorsOf(user));
        assertTrue(user.isActive());
    }

    @Test
    void newUserTrimsTheUsername() {
        assertEquals("ana", User.newUser("  ana ", "hash", Set.of(Role.NURSE)).getUsername());
    }

    @Test
    void validateRequiresAUsernameWithoutSpacesAndARole() {
        assertEquals(
                List.of("username must not be blank", "roles must have at least one role"),
                errorsOf(User.newUser("", "hash", Set.of())));
        assertEquals(
                List.of("username must not contain spaces"),
                errorsOf(User.newUser("ana maria", "hash", Set.of(Role.NURSE))));
    }

    @Test
    void canOnlyWhatItsRolesAllowWhileActive() {
        User user = Fixtures.user(Role.DOCTOR);

        assertTrue(user.can(Role.DOCTOR));
        assertFalse(user.can(Role.ADMIN));
        assertFalse(user.update(Set.of(Role.DOCTOR), false).can(Role.DOCTOR));
    }

    @Test
    void passwordNeedsAtLeastEightCharacters() {
        Notification notification = Notification.create();

        new PasswordValidator("1234567", notification).validate();
        new PasswordValidator("12345678", notification).validate();

        assertEquals(1, notification.getErrors().size());
    }
}
