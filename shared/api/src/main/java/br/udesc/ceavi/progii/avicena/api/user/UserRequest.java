package br.udesc.ceavi.progii.avicena.api.user;

import java.util.Set;

public record UserRequest(String username, String password, Set<Role> roles, boolean active) {
    public UserRequest {
        roles = Set.copyOf(roles);
    }
}
