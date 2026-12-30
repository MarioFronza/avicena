package br.udesc.ceavi.progii.avicena.application.session.create;

import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;

public final class DefaultCreateSessionUseCase implements CreateSessionUseCase {

    private final UserGateway users;
    private final PasswordHasher hasher;

    public DefaultCreateSessionUseCase(UserGateway users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    @Override
    public CreateSessionOutput execute(CreateSessionCommand command) {
        String username = command.username() == null ? "" : command.username().trim();
        return users.findByUsername(username)
                .filter(User::active)
                .filter(user -> command.password() != null && hasher.matches(command.password(), user.passwordHash()))
                .map(CreateSessionOutput::from)
                .orElseThrow(() -> DomainException.with("Invalid username or password"));
    }
}
