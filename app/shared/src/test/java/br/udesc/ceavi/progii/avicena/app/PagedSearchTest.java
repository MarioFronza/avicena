package br.udesc.ceavi.progii.avicena.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.api.Page;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class PagedSearchTest {

    private final List<String> rows = new ArrayList<>(
            IntStream.rangeClosed(1, 5).mapToObj(i -> "row " + i).toList());
    private final PagedSearch<String> search = new PagedSearch<>(this::fetch, 2);

    @Test
    void searchStartsOnTheFirstPage() {
        Page<String> page = search.search("  row ");

        assertEquals(List.of("row 1", "row 2"), page.items());
        assertEquals("Page 1 of 3 · 5 records", search.status());
        assertFalse(search.hasPrevious());
        assertTrue(search.hasNext());
    }

    @Test
    void nextAndPreviousStayWithinThePages() {
        search.search("");

        search.next();
        assertEquals(List.of("row 5"), search.next().items());
        assertEquals(List.of("row 5"), search.next().items());
        assertEquals(List.of("row 3", "row 4"), search.previous().items());
    }

    @Test
    void reloadStepsBackWhenTheLastPageEmptied() {
        search.search("");
        search.next();
        search.next();
        rows.remove("row 5");

        assertEquals(List.of("row 3", "row 4"), search.reload().items());
    }

    @Test
    void anEmptyResultIsOnePage() {
        search.search("nothing");

        assertEquals("Page 1 of 1 · 0 records", search.status());
    }

    private Page<String> fetch(int page, int perPage, String terms) {
        List<String> matches = rows.stream().filter(row -> row.contains(terms)).toList();
        List<String> items =
                matches.stream().skip((long) page * perPage).limit(perPage).toList();
        return new Page<>(page, perPage, matches.size(), items);
    }
}
