package br.udesc.ceavi.progii.avicena.application.user.setup.check;

import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;

public final class DefaultCheckSetupUseCase implements CheckSetupUseCase {

    private final UserGateway users;

    public DefaultCheckSetupUseCase(UserGateway users) {
        this.users = users;
    }

    @Override
    public Boolean execute() {
        return !users.existsAny();
    }
}
