package br.udesc.ceavi.progii.avicena.application.user.update;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.util.Optional;

public final class DefaultUpdateUserUseCase implements UpdateUserUseCase {

    private final UserGateway users;
    private final PasswordHasher hasher;

    public DefaultUpdateUserUseCase(UserGateway users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    @Override
    public UpdateUserOutput execute(UpdateUserCommand command) {
        User user = users.findById(command.id())
                .orElseThrow(() -> NotFoundException.with(User.class, command.id()))
                .update(command.roles(), command.active());
        Optional<String> newPassword =
                Optional.ofNullable(command.newPassword()).filter(password -> !password.isEmpty());
        Notification notification = Notification.create();
        user.validate(notification);
        newPassword.ifPresent(password -> User.validatePassword(password, notification));
        notification.throwIfError("Could not update the user");
        User saved = newPassword.map(hasher::hash).map(user::withPassword).orElse(user);
        return UpdateUserOutput.from(users.update(saved));
    }
}
