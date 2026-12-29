package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.get;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryDoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

class GetDoctorByIdUseCaseTest {

    private final InMemoryDoctorGateway doctors = new InMemoryDoctorGateway();
    private final GetDoctorByIdUseCase useCase = new DefaultGetDoctorByIdUseCase(doctors);

    @Test
    void getReturnsTheStoredDoctor() {
        Doctor doctor = doctors.create(Fixtures.doctor());

        assertEquals(DoctorOutput.from(doctor), useCase.execute(doctor.getId()));
    }

    @Test
    void getFailsForAMissingDoctor() {
        DoctorID id = DoctorID.unique();

        NotFoundException exception = assertThrows(NotFoundException.class, () -> useCase.execute(id));

        assertEquals("Doctor with ID " + id + " was not found", exception.getMessage());
    }
}
