package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.Page;
import java.util.List;

public final class PagedSearch<T> {

    public interface Source<T> {

        Page<T> fetch(int page, int perPage, String terms);
    }

    private final Source<T> source;
    private final int perPage;
    private String terms = "";
    private Page<T> current;

    public PagedSearch(Source<T> source, int perPage) {
        this.source = source;
        this.perPage = perPage;
        this.current = new Page<>(0, perPage, 0, List.of());
    }

    public Page<T> search(String terms) {
        this.terms = terms == null ? "" : terms.strip();
        return load(0);
    }

    public Page<T> reload() {
        Page<T> page = load(current.page());
        return page.items().isEmpty() && page.page() > 0 ? load(page.pages() - 1) : page;
    }

    public Page<T> next() {
        return hasNext() ? load(current.page() + 1) : current;
    }

    public Page<T> previous() {
        return hasPrevious() ? load(current.page() - 1) : current;
    }

    public boolean hasNext() {
        return current.page() + 1 < current.pages();
    }

    public boolean hasPrevious() {
        return current.page() > 0;
    }

    public String status() {
        return "Page " + (current.page() + 1) + " of " + current.pages() + " · " + current.total()
                + (current.total() == 1 ? " record" : " records");
    }

    private Page<T> load(int page) {
        current = source.fetch(page, perPage, terms);
        return current;
    }
}
