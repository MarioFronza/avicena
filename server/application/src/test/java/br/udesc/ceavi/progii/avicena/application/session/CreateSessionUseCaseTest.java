package br.udesc.ceavi.progii.avicena.application.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionCommand;
import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionOutput;
import br.udesc.ceavi.progii.avicena.application.session.create.DefaultCreateSessionUseCase;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryUserGateway;
import br.udesc.ceavi.progii.avicena.application.support.PlainPasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CreateSessionUseCaseTest {

    private final InMemoryUserGateway users = new InMemoryUserGateway();
    private final DefaultCreateSessionUseCase useCase =
            new DefaultCreateSessionUseCase(users, new PlainPasswordHasher());
    private final User ana = users.create(User.newUser("ana", "hashed:secret123", Set.of(Role.DOCTOR)));

    @Test
    void signInReturnsTheUserAndRoles() {
        CreateSessionOutput session = useCase.execute(new CreateSessionCommand(" ana ", "secret123"));

        assertEquals(new CreateSessionOutput(ana.getId(), "ana", Set.of(Role.DOCTOR)), session);
    }

    @ParameterizedTest
    @CsvSource({"ana, wrong", "bob, secret123", "ana,"})
    void signInRejectsWrongCredentials(String username, String password) {
        DomainException exception = assertThrows(
                DomainException.class, () -> useCase.execute(new CreateSessionCommand(username, password)));

        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void signInRejectsAnInactiveUser() {
        users.update(ana.update(ana.getRoles(), false));

        assertThrows(DomainException.class, () -> useCase.execute(new CreateSessionCommand("ana", "secret123")));
    }
}
