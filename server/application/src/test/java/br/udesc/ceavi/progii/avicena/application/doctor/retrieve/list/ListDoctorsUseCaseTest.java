package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryDoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListDoctorsUseCaseTest {

    private final InMemoryDoctorGateway doctors = new InMemoryDoctorGateway();
    private final ListDoctorsUseCase useCase = new DefaultListDoctorsUseCase(doctors);

    @Test
    void listReturnsOnePageOfMatches() {
        doctors.create(Fixtures.doctor());
        Doctor second = doctors.create(Fixtures.doctor());
        doctors.create(Fixtures.doctor());

        Pagination<DoctorListOutput> page = useCase.execute(new SearchQuery(1, 1, ""));

        assertEquals(3, page.total());
        assertEquals(List.of(DoctorListOutput.from(second)), page.items());
    }

    @Test
    void listFormatsTheCpf() {
        Doctor doctor = doctors.create(Fixtures.doctor());

        String cpf =
                useCase.execute(new SearchQuery(0, 10, "")).items().getFirst().cpf();

        assertEquals(doctor.getPerson().cpf().formatted(), cpf);
    }
}
