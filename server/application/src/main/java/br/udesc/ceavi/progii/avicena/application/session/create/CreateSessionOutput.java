package br.udesc.ceavi.progii.avicena.application.session.create;

import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.util.Set;

public record CreateSessionOutput(UserID userId, String username, Set<Role> roles) {

    public static CreateSessionOutput from(User user) {
        return new CreateSessionOutput(user.getId(), user.getUsername(), user.getRoles());
    }
}
