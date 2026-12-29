package br.udesc.ceavi.progii.avicena.application.user.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;

public class DefaultListUsersUseCase extends ListUsersUseCase {

    private final UserGateway users;

    public DefaultListUsersUseCase(UserGateway users) {
        this.users = users;
    }

    @Override
    public Pagination<UserListOutput> execute(SearchQuery query) {
        return users.findAll(query).map(UserListOutput::from);
    }
}
