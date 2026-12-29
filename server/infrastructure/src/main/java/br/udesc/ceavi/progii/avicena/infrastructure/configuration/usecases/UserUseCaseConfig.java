package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionUseCase;
import br.udesc.ceavi.progii.avicena.application.session.create.DefaultCreateSessionUseCase;
import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.create.DefaultCreateUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.delete.DefaultDeleteUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.delete.DeleteUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.retrieve.list.DefaultListUsersUseCase;
import br.udesc.ceavi.progii.avicena.application.user.retrieve.list.ListUsersUseCase;
import br.udesc.ceavi.progii.avicena.application.user.setup.check.CheckSetupUseCase;
import br.udesc.ceavi.progii.avicena.application.user.setup.check.DefaultCheckSetupUseCase;
import br.udesc.ceavi.progii.avicena.application.user.setup.create.CreateAdministratorUseCase;
import br.udesc.ceavi.progii.avicena.application.user.setup.create.DefaultCreateAdministratorUseCase;
import br.udesc.ceavi.progii.avicena.application.user.update.DefaultUpdateUserUseCase;
import br.udesc.ceavi.progii.avicena.application.user.update.UpdateUserUseCase;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;

public record UserUseCaseConfig(
        CreateUserUseCase create,
        UpdateUserUseCase update,
        DeleteUserUseCase delete,
        ListUsersUseCase list,
        CheckSetupUseCase checkSetup,
        CreateAdministratorUseCase createAdministrator,
        CreateSessionUseCase createSession) {

    public static UserUseCaseConfig of(UserGateway users, PasswordHasher hasher) {
        CreateUserUseCase create = new DefaultCreateUserUseCase(users, hasher);
        return new UserUseCaseConfig(
                create,
                new DefaultUpdateUserUseCase(users, hasher),
                new DefaultDeleteUserUseCase(users),
                new DefaultListUsersUseCase(users),
                new DefaultCheckSetupUseCase(users),
                new DefaultCreateAdministratorUseCase(users, create),
                new DefaultCreateSessionUseCase(users, hasher));
    }
}
