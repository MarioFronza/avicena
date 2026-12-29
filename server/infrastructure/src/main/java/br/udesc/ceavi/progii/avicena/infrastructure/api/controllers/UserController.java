package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.user.UserAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserRequest;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserCommand;
import br.udesc.ceavi.progii.avicena.application.user.setup.create.CreateAdministratorCommand;
import br.udesc.ceavi.progii.avicena.application.user.update.UpdateUserCommand;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.PaginationPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.UserUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.user.presenters.UserApiPresenter;

public final class UserController implements UserAPI {

    private final UserUseCaseConfig useCases;

    public UserController(UserUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(UserRequest request) {
        return handle(() -> useCases.create()
                .execute(new CreateUserCommand(
                        request.username(), request.password(), UserApiPresenter.toRoles(request.roles())))
                .id()
                .toString());
    }

    @Override
    public void update(String id, UserRequest request) {
        handle(() -> useCases.update()
                .execute(new UpdateUserCommand(
                        UserID.from(id),
                        UserApiPresenter.toRoles(request.roles()),
                        request.active(),
                        request.password())));
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(UserID.from(id)));
    }

    @Override
    public Page<UserResponse> list(int page, int perPage, String terms) {
        return handle(() -> PaginationPresenter.present(
                useCases.list().execute(new SearchQuery(page, perPage, terms)), UserApiPresenter::present));
    }

    @Override
    public boolean needsSetup() {
        return handle(() -> useCases.checkSetup().execute());
    }

    @Override
    public String setUp(String username, String password) {
        return handle(() -> useCases.createAdministrator()
                .execute(new CreateAdministratorCommand(username, password))
                .id()
                .toString());
    }
}
