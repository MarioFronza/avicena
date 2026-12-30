package br.udesc.ceavi.progii.avicena.api.user;

import java.util.Set;

public record UserResponse(String id, String username, Set<Role> roles, boolean active) {
    public UserResponse {
        roles = Set.copyOf(roles);
    }
}
