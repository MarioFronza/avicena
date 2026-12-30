package br.udesc.ceavi.progii.avicena.api.session;

import br.udesc.ceavi.progii.avicena.api.user.Role;
import java.util.Set;

public record Session(String userId, String username, Set<Role> roles) {
    public Session {
        roles = Set.copyOf(roles);
    }

    public boolean is(Role role) {
        return roles.contains(role);
    }
}
