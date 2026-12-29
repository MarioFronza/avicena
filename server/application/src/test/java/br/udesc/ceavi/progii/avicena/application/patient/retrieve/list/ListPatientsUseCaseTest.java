package br.udesc.ceavi.progii.avicena.application.patient.retrieve.list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryPatientGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListPatientsUseCaseTest {

    private final InMemoryPatientGateway patients = new InMemoryPatientGateway();
    private final ListPatientsUseCase useCase = new DefaultListPatientsUseCase(patients);

    @Test
    void listReturnsOnePageOfMatches() {
        patients.create(Fixtures.patient());
        Patient second = patients.create(Fixtures.patient());
        patients.create(Fixtures.patient());

        Pagination<PatientListOutput> page = useCase.execute(new SearchQuery(1, 1, ""));

        assertEquals(3, page.total());
        assertEquals(List.of(PatientListOutput.from(second)), page.items());
    }

    @Test
    void listFormatsTheCpf() {
        Patient patient = patients.create(Fixtures.patient());

        String cpf =
                useCase.execute(new SearchQuery(0, 10, "")).items().getFirst().cpf();

        assertEquals(patient.getPerson().cpf().formatted(), cpf);
    }
}
