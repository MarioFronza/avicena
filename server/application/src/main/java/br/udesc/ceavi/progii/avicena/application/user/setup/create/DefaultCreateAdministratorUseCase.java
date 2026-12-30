package br.udesc.ceavi.progii.avicena.application.user.setup.create;

import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserCommand;
import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserOutput;
import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserUseCase;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import java.util.Set;

public final class DefaultCreateAdministratorUseCase implements CreateAdministratorUseCase {

    private final UserGateway users;
    private final CreateUserUseCase createUser;

    public DefaultCreateAdministratorUseCase(UserGateway users, CreateUserUseCase createUser) {
        this.users = users;
        this.createUser = createUser;
    }

    @Override
    public CreateUserOutput execute(CreateAdministratorCommand command) {
        if (users.existsAny()) throw DomainException.with("Avicena is already set up");
        return createUser.execute(new CreateUserCommand(command.username(), command.password(), Set.of(Role.ADMIN)));
    }
}
