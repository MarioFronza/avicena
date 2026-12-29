package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Rows<T extends AggregateRoot<ID>, ID extends Identifier> {

    private final Map<ID, T> rows = new LinkedHashMap<>();

    public T create(T aggregate) {
        rows.put(aggregate.id(), aggregate);
        return aggregate;
    }

    public T update(T aggregate) {
        if (!rows.containsKey(aggregate.id())) throw new IllegalStateException("not stored: " + aggregate.id());
        return create(aggregate);
    }

    public void delete(ID id) {
        rows.remove(id);
    }

    public Optional<T> find(ID id) {
        return Optional.ofNullable(rows.get(id));
    }

    public List<T> findAll(Collection<ID> ids) {
        return ids.stream().map(rows::get).filter(Objects::nonNull).toList();
    }

    public List<T> all() {
        return List.copyOf(rows.values());
    }

    public Optional<T> first(Predicate<T> matches) {
        return rows.values().stream().filter(matches).findFirst();
    }

    public <K extends Comparable<? super K>> List<T> where(Predicate<T> matches, Function<T, K> order) {
        return rows.values().stream()
                .filter(matches)
                .sorted(Comparator.comparing(order))
                .toList();
    }

    public Pagination<T> page(SearchQuery query, Function<T, String> searchable) {
        List<T> matches = where(
                row -> searchable
                        .apply(row)
                        .toLowerCase()
                        .contains(query.terms().toLowerCase()),
                searchable);
        List<T> items =
                matches.stream().skip(query.offset()).limit(query.perPage()).toList();
        return new Pagination<>(query.page(), query.perPage(), matches.size(), items);
    }
}
