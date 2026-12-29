package br.udesc.ceavi.progii.avicena.application.user.update;

import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;

public record UpdateUserOutput(UserID id) {

    public static UpdateUserOutput from(User user) {
        return new UpdateUserOutput(user.getId());
    }
}
