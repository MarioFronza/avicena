package br.udesc.ceavi.progii.avicena.application.user.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.util.Set;

public record UserListOutput(UserID id, String username, Set<Role> roles, boolean active) {

    public static UserListOutput from(User user) {
        return new UserListOutput(user.getId(), user.getUsername(), user.getRoles(), user.isActive());
    }
}
