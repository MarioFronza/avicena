package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.util.List;
import java.util.Optional;

public final class InMemoryUserGateway implements UserGateway {

    private final Rows<User, UserID> rows = new Rows<>();

    @Override
    public User create(User user) {
        return rows.create(user);
    }

    @Override
    public User update(User user) {
        return rows.update(user);
    }

    @Override
    public void deleteById(UserID id) {
        rows.delete(id);
    }

    @Override
    public Optional<User> findById(UserID id) {
        return rows.find(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return rows.first(row -> row.username().equals(username));
    }

    @Override
    public Pagination<User> findAll(SearchQuery query) {
        return rows.page(query, User::username);
    }

    @Override
    public boolean existsAny() {
        return !rows.all().isEmpty();
    }

    public List<User> all() {
        return rows.all();
    }
}
