package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListReceptionistsUseCaseTest {

    private final InMemoryReceptionistGateway receptionists = new InMemoryReceptionistGateway();
    private final ListReceptionistsUseCase useCase = new DefaultListReceptionistsUseCase(receptionists);

    @Test
    void listReturnsOnePageOfMatches() {
        receptionists.create(Fixtures.receptionist());
        Receptionist second = receptionists.create(Fixtures.receptionist());
        receptionists.create(Fixtures.receptionist());

        Pagination<ReceptionistListOutput> page = useCase.execute(new SearchQuery(1, 1, ""));

        assertEquals(3, page.total());
        assertEquals(List.of(ReceptionistListOutput.from(second)), page.items());
    }

    @Test
    void listFormatsTheCpf() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());

        String cpf =
                useCase.execute(new SearchQuery(0, 10, "")).items().getFirst().cpf();

        assertEquals(receptionist.getPerson().cpf().formatted(), cpf);
    }
}
