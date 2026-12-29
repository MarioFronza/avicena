package br.udesc.ceavi.progii.avicena.domain.pagination;

import java.util.List;
import java.util.function.Function;

public record Pagination<T>(int currentPage, int perPage, long total, List<T> items) {

    public Pagination {
        items = List.copyOf(items);
    }

    public <R> Pagination<R> map(Function<T, R> mapper) {
        return new Pagination<>(
                currentPage, perPage, total, items.stream().map(mapper).toList());
    }
}
