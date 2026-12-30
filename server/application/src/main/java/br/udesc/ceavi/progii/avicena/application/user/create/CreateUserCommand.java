package br.udesc.ceavi.progii.avicena.application.user.create;

import br.udesc.ceavi.progii.avicena.domain.user.Role;
import java.util.Set;

public record CreateUserCommand(String username, String password, Set<Role> roles) {
    public CreateUserCommand {
        roles = Set.copyOf(roles);
    }
}
