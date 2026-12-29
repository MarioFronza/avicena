package br.udesc.ceavi.progii.avicena.application.patient.retrieve.get;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryPatientGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import org.junit.jupiter.api.Test;

class GetPatientByIdUseCaseTest {

    private final InMemoryPatientGateway patients = new InMemoryPatientGateway();
    private final GetPatientByIdUseCase useCase = new DefaultGetPatientByIdUseCase(patients);

    @Test
    void getReturnsTheStoredPatient() {
        Patient patient = patients.create(Fixtures.patient());

        assertEquals(PatientOutput.from(patient), useCase.execute(patient.getId()));
    }

    @Test
    void getFailsForAMissingPatient() {
        PatientID id = PatientID.unique();

        NotFoundException exception = assertThrows(NotFoundException.class, () -> useCase.execute(id));

        assertEquals("Patient with ID " + id + " was not found", exception.getMessage());
    }
}
