package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class InMemoryPeopleGateway<T extends PersonRole<ID>, ID extends Identifier>
        implements PeopleGateway<T, ID> {

    private final Rows<T, ID> rows = new Rows<>();

    @Override
    public T create(T person) {
        return rows.create(person);
    }

    @Override
    public T update(T person) {
        return rows.update(person);
    }

    @Override
    public void deleteById(ID id) {
        rows.delete(id);
    }

    @Override
    public Optional<T> findById(ID id) {
        return rows.find(id);
    }

    @Override
    public Optional<T> findByCpf(Cpf cpf) {
        return rows.first(row -> row.person().cpf().equals(cpf));
    }

    @Override
    public List<T> findAllById(Collection<ID> ids) {
        return rows.findAll(ids);
    }

    @Override
    public Pagination<T> findAll(SearchQuery query) {
        return rows.page(query, row -> row.person().name());
    }

    public List<T> all() {
        return rows.all();
    }
}
