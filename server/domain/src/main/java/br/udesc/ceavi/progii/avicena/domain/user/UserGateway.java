package br.udesc.ceavi.progii.avicena.domain.user;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import java.util.Optional;

public interface UserGateway {

    User create(User user);

    User update(User user);

    void deleteById(UserID id);

    Optional<User> findById(UserID id);

    Optional<User> findByUsername(String username);

    Pagination<User> findAll(SearchQuery query);

    boolean existsAny();
}
