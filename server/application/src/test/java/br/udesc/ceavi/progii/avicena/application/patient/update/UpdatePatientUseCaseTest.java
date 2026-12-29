package br.udesc.ceavi.progii.avicena.application.patient.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryPatientGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpdatePatientUseCaseTest {

    private final InMemoryPatientGateway patients = new InMemoryPatientGateway();
    private final UpdatePatientUseCase useCase = new DefaultUpdatePatientUseCase(patients);

    @Test
    void updateReplacesTheDataAndKeepsTheIdentity() {
        Patient patient = patients.create(Fixtures.patient());
        Person person = new Person(
                "Renamed",
                patient.getPerson().cpf(),
                "1234",
                null,
                patient.getPerson().maritalStatus());

        useCase.execute(new UpdatePatientCommand(patient.getId(), person));

        assertEquals(person, patients.findById(patient.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateRejectsTheCpfOfAnotherPatient() {
        Patient patient = patients.create(Fixtures.patient());
        Patient other = patients.create(Fixtures.patient());
        Person person = Fixtures.person("Ana");
        Person stolen =
                new Person(person.name(), other.getPerson().cpf(), person.phone(), null, person.maritalStatus());

        NotificationException exception = assertThrows(
                NotificationException.class, () -> useCase.execute(new UpdatePatientCommand(patient.getId(), stolen)));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void updateFailsForAMissingPatient() {
        Patient patient = Fixtures.patient();

        assertThrows(
                NotFoundException.class,
                () -> useCase.execute(new UpdatePatientCommand(PatientID.unique(), patient.getPerson())));
    }
}
