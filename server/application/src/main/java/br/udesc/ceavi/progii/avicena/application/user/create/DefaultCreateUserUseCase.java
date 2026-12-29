package br.udesc.ceavi.progii.avicena.application.user.create;

import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordValidator;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreateUserUseCase extends CreateUserUseCase {

    private final UserGateway users;
    private final PasswordHasher hasher;

    public DefaultCreateUserUseCase(UserGateway users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    @Override
    public CreateUserOutput execute(CreateUserCommand command) {
        Notification notification = Notification.create();
        new PasswordValidator(command.password(), notification).validate();
        User user = User.newUser(
                command.username(), notification.hasError() ? null : hasher.hash(command.password()), command.roles());
        user.validate(notification);
        if (user.getUsername() != null
                && users.findByUsername(user.getUsername()).isPresent())
            notification.append(new Error("username", "is already taken"));
        notification.throwIfError("Could not create the user");
        return CreateUserOutput.from(users.create(user));
    }
}
