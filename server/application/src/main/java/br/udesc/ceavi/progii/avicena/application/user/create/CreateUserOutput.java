package br.udesc.ceavi.progii.avicena.application.user.create;

import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;

public record CreateUserOutput(UserID id) {

    public static CreateUserOutput from(User user) {
        return new CreateUserOutput(user.getId());
    }
}
