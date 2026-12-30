package br.udesc.ceavi.progii.avicena.application.user.update;

import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.util.Set;

public record UpdateUserCommand(UserID id, Set<Role> roles, boolean active, String newPassword) {
    public UpdateUserCommand {
        roles = Set.copyOf(roles);
    }
}
