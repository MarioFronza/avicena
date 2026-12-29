package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PeopleGateway<T extends PersonRole<ID>, ID extends Identifier> {

    T create(T person);

    T update(T person);

    void deleteById(ID id);

    Optional<T> findById(ID id);

    Optional<T> findByCpf(Cpf cpf);

    List<T> findAllById(Collection<ID> ids);

    Pagination<T> findAll(SearchQuery query);
}
