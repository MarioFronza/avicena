package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.util.Optional;

public class InMemoryUserGateway extends InMemoryGateway<User, UserID> implements UserGateway {

    public InMemoryUserGateway() {
        super(row -> User.with(row.getId(), row.getUsername(), row.getPasswordHash(), row.isActive(), row.getRoles()));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return first(row -> row.getUsername().equals(username));
    }

    @Override
    public Pagination<User> findAll(SearchQuery query) {
        return page(query, User::getUsername);
    }

    @Override
    public boolean existsAny() {
        return !rows.isEmpty();
    }
}
