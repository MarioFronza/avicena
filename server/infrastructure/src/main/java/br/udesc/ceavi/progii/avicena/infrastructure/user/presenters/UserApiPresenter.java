package br.udesc.ceavi.progii.avicena.infrastructure.user.presenters;

import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionOutput;
import br.udesc.ceavi.progii.avicena.application.user.retrieve.list.UserListOutput;
import java.util.Set;
import java.util.stream.Collectors;

public final class UserApiPresenter {

    private UserApiPresenter() {}

    public static UserResponse present(UserListOutput output) {
        return new UserResponse(output.id().toString(), output.username(), roles(output.roles()), output.active());
    }

    public static Session present(CreateSessionOutput output) {
        return new Session(output.userId().toString(), output.username(), roles(output.roles()));
    }

    public static Set<br.udesc.ceavi.progii.avicena.domain.user.Role> toRoles(Set<Role> roles) {
        if (roles == null) return Set.of();
        return roles.stream()
                .map(role -> br.udesc.ceavi.progii.avicena.domain.user.Role.valueOf(role.name()))
                .collect(Collectors.toSet());
    }

    private static Set<Role> roles(Set<br.udesc.ceavi.progii.avicena.domain.user.Role> roles) {
        return roles.stream().map(role -> Role.valueOf(role.name())).collect(Collectors.toSet());
    }
}
