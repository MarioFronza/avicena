package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryNurseGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListNursesUseCaseTest {

    private final InMemoryNurseGateway nurses = new InMemoryNurseGateway();
    private final ListNursesUseCase useCase = new DefaultListNursesUseCase(nurses);

    @Test
    void listReturnsOnePageOfMatches() {
        nurses.create(Fixtures.nurse());
        Nurse second = nurses.create(Fixtures.nurse());
        nurses.create(Fixtures.nurse());

        Pagination<NurseListOutput> page = useCase.execute(new SearchQuery(1, 1, ""));

        assertEquals(3, page.total());
        assertEquals(List.of(NurseListOutput.from(second)), page.items());
    }

    @Test
    void listFormatsTheCpf() {
        Nurse nurse = nurses.create(Fixtures.nurse());

        String cpf =
                useCase.execute(new SearchQuery(0, 10, "")).items().getFirst().cpf();

        assertEquals(nurse.getPerson().cpf().formatted(), cpf);
    }
}
