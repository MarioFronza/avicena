package br.udesc.ceavi.progii.avicena.application.user.update;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordValidator;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultUpdateUserUseCase extends UpdateUserUseCase {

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
        Notification notification = Notification.create();
        user.validate(notification);
        boolean changesPassword =
                command.newPassword() != null && !command.newPassword().isEmpty();
        if (changesPassword) new PasswordValidator(command.newPassword(), notification).validate();
        notification.throwIfError("Could not update the user");
        if (changesPassword) user.changePassword(hasher.hash(command.newPassword()));
        return UpdateUserOutput.from(users.update(user));
    }
}
