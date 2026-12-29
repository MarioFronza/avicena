package br.udesc.ceavi.progii.avicena.application.user.delete;

import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;

public class DefaultDeleteUserUseCase extends DeleteUserUseCase {

    private final UserGateway users;

    public DefaultDeleteUserUseCase(UserGateway users) {
        this.users = users;
    }

    @Override
    public void execute(UserID id) {
        users.deleteById(id);
    }
}
