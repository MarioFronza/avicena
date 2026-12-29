package br.udesc.ceavi.progii.avicena.api;

import java.util.List;

public record Page<T>(int page, int perPage, long total, List<T> items) {
    public Page {
        items = List.copyOf(items);
    }

    public int pages() {
        return (int) Math.max(1, (total + perPage - 1) / perPage);
    }
}
