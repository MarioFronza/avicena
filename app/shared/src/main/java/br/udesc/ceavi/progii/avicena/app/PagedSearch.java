package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.Page;
import java.util.List;
import java.util.Optional;

public record PagedSearch<T>(Source<T> source, String terms, Page<T> page) {

    @FunctionalInterface
    public interface Source<T> {

        Page<T> fetch(int page, int perPage, String terms);
    }

    public static <T> PagedSearch<T> over(Source<T> source, int perPage) {
        return new PagedSearch<>(source, "", new Page<>(0, perPage, 0, List.of()));
    }

    public PagedSearch<T> search(String terms) {
        return load(Optional.ofNullable(terms).map(String::strip).orElse(""), 0);
    }

    public PagedSearch<T> reload() {
        PagedSearch<T> reloaded = load(terms, page.page());
        return reloaded.emptiedPastTheFirstPage() ? load(terms, reloaded.page().pages() - 1) : reloaded;
    }

    public PagedSearch<T> next() {
        return hasNext() ? load(terms, page.page() + 1) : this;
    }

    public PagedSearch<T> previous() {
        return hasPrevious() ? load(terms, page.page() - 1) : this;
    }

    public boolean hasNext() {
        return page.page() + 1 < page.pages();
    }

    public boolean hasPrevious() {
        return page.page() > 0;
    }

    public String status() {
        return "Page " + (page.page() + 1) + " of " + page.pages() + " · " + page.total()
                + (page.total() == 1 ? " record" : " records");
    }

    private boolean emptiedPastTheFirstPage() {
        return page.items().isEmpty() && page.page() > 0;
    }

    private PagedSearch<T> load(String terms, int index) {
        return new PagedSearch<>(source, terms, source.fetch(index, page.perPage(), terms));
    }
}
