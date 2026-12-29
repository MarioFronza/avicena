package br.udesc.ceavi.progii.avicena.domain.pagination;

public record SearchQuery(int page, int perPage, String terms) {

    public SearchQuery {
        if (page < 0) throw new IllegalArgumentException("page must not be negative");
        if (perPage <= 0) throw new IllegalArgumentException("perPage must be positive");
        terms = terms == null ? "" : terms.trim();
    }

    public long offset() {
        return (long) page * perPage;
    }
}
