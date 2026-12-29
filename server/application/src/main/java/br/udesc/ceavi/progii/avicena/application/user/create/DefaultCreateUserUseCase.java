package br.udesc.ceavi.progii.avicena.application.user.create;

import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.util.Optional;

public final class DefaultCreateUserUseCase implements CreateUserUseCase {

    private final UserGateway users;
    private final PasswordHasher hasher;

    public DefaultCreateUserUseCase(UserGateway users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    @Override
    public CreateUserOutput execute(CreateUserCommand command) {
        Notification notification = Notification.create();
        User.validatePassword(command.password(), notification);
        User user = User.newUser(command.username(), hashIfValid(command.password(), notification), command.roles());
        user.validate(notification);
        Validator.on(notification).check(!taken(user.username()), "username", "is already taken");
        notification.throwIfError("Could not create the user");
        return CreateUserOutput.from(users.create(user));
    }

    private String hashIfValid(String password, Notification notification) {
        return notification.hasError() ? null : hasher.hash(password);
    }

    private boolean taken(String username) {
        return Optional.ofNullable(username).flatMap(users::findByUsername).isPresent();
    }
}
