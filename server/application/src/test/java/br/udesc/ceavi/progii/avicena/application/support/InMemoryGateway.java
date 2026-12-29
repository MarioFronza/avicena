package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public class InMemoryGateway<T extends AggregateRoot<ID>, ID extends Identifier> {

    protected final Map<ID, T> rows = new LinkedHashMap<>();
    private final UnaryOperator<T> copy;

    protected InMemoryGateway(UnaryOperator<T> copy) {
        this.copy = copy;
    }

    public T create(T aggregate) {
        rows.put(aggregate.getId(), copy.apply(aggregate));
        return aggregate;
    }

    public T update(T aggregate) {
        if (!rows.containsKey(aggregate.getId())) throw new IllegalStateException("not stored: " + aggregate.getId());
        rows.put(aggregate.getId(), copy.apply(aggregate));
        return aggregate;
    }

    public void deleteById(ID id) {
        rows.remove(id);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(rows.get(id)).map(copy);
    }

    public List<T> findAllById(Collection<ID> ids) {
        return ids.stream().map(rows::get).filter(row -> row != null).map(copy).toList();
    }

    public List<T> all() {
        return rows.values().stream().map(copy).toList();
    }

    protected Optional<T> first(Predicate<T> matches) {
        return rows.values().stream().filter(matches).findFirst().map(copy);
    }

    protected List<T> where(Predicate<T> matches) {
        return rows.values().stream().filter(matches).map(copy).toList();
    }

    protected Pagination<T> page(SearchQuery query, Function<T, String> searchable) {
        List<T> matches = where(row ->
                searchable.apply(row).toLowerCase().contains(query.terms().toLowerCase()));
        List<T> items =
                matches.stream().skip(query.offset()).limit(query.perPage()).toList();
        return new Pagination<>(query.page(), query.perPage(), matches.size(), items);
    }
}
