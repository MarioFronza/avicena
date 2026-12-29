package br.udesc.ceavi.progii.avicena.domain.pagination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class SearchQueryTest {

    @Test
    void offsetSkipsThePreviousPages() {
        assertEquals(40, new SearchQuery(2, 20, null).offset());
    }

    @Test
    void termsAreTrimmed() {
        assertEquals("ana", new SearchQuery(0, 10, "  ana ").terms());
    }

    @Test
    void rejectsANegativePageOrAnEmptyPageSize() {
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery(-1, 10, ""));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery(0, 0, ""));
    }

    @Test
    void mapKeepsThePageAndConvertsTheItems() {
        Pagination<Integer> page = new Pagination<>(1, 2, 3, List.of(1, 2));

        assertEquals(new Pagination<>(1, 2, 3, List.of("1", "2")), page.map(String::valueOf));
    }
}
