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
    private final PagedSearch<String> search = PagedSearch.over(this::fetch, 2);

    @Test
    void searchStartsOnTheFirstPage() {
        PagedSearch<String> found = search.search("  row ");

        assertEquals(List.of("row 1", "row 2"), found.page().items());
        assertEquals("Page 1 of 3 · 5 records", found.status());
        assertFalse(found.hasPrevious());
        assertTrue(found.hasNext());
    }

    @Test
    void nextAndPreviousStayWithinThePages() {
        PagedSearch<String> last = search.search("").next().next();

        assertEquals(List.of("row 5"), last.page().items());
        assertEquals(List.of("row 5"), last.next().page().items());
        assertEquals(List.of("row 3", "row 4"), last.previous().page().items());
    }

    @Test
    void movingReturnsANewSearchAndKeepsTheOriginal() {
        PagedSearch<String> first = search.search("");

        first.next();

        assertEquals(0, first.page().page());
    }

    @Test
    void reloadStepsBackWhenTheLastPageEmptied() {
        PagedSearch<String> last = search.search("").next().next();
        rows.remove("row 5");

        assertEquals(List.of("row 3", "row 4"), last.reload().page().items());
    }

    @Test
    void anEmptyResultIsOnePage() {
        assertEquals("Page 1 of 1 · 0 records", search.search("nothing").status());
    }

    private Page<String> fetch(int page, int perPage, String terms) {
        List<String> matches = rows.stream().filter(row -> row.contains(terms)).toList();
        List<String> items =
                matches.stream().skip((long) page * perPage).limit(perPage).toList();
        return new Page<>(page, perPage, matches.size(), items);
    }
}
