package br.udesc.ceavi.progii.avicena.infrastructure.api;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import java.util.function.Function;

public final class PaginationPresenter {

    private PaginationPresenter() {}

    public static <T, R> Page<R> present(Pagination<T> pagination, Function<T, R> item) {
        return new Page<>(
                pagination.currentPage(),
                pagination.perPage(),
                pagination.total(),
                pagination.items().stream().map(item).toList());
    }
}
