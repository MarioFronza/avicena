package br.udesc.ceavi.progii.avicena.infrastructure.user.presenters;

import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionOutput;
import br.udesc.ceavi.progii.avicena.application.user.retrieve.list.UserListOutput;
import br.udesc.ceavi.progii.avicena.infrastructure.api.Values;
import java.util.Optional;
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
        return convert(roles, br.udesc.ceavi.progii.avicena.domain.user.Role.class);
    }

    private static Set<Role> roles(Set<br.udesc.ceavi.progii.avicena.domain.user.Role> roles) {
        return convert(roles, Role.class);
    }

    private static <E extends Enum<E>> Set<E> convert(Set<? extends Enum<?>> roles, Class<E> type) {
        return Optional.ofNullable(roles).orElse(Set.of()).stream()
                .map(role -> Values.convert(role, type))
                .collect(Collectors.toSet());
    }
}
