package br.udesc.ceavi.progii.avicena.application.doctor.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryDoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpdateDoctorUseCaseTest {

    private final InMemoryDoctorGateway doctors = new InMemoryDoctorGateway();
    private final UpdateDoctorUseCase useCase = new DefaultUpdateDoctorUseCase(doctors);

    @Test
    void updateReplacesTheDataAndKeepsTheIdentity() {
        Doctor doctor = doctors.create(Fixtures.doctor());
        Person person = new Person(
                "Renamed",
                doctor.getPerson().cpf(),
                "1234",
                null,
                doctor.getPerson().maritalStatus());

        useCase.execute(new UpdateDoctorCommand(doctor.getId(), person, doctor.getCrm(), doctor.getSpecialty()));

        assertEquals(person, doctors.findById(doctor.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateRejectsTheCpfOfAnotherDoctor() {
        Doctor doctor = doctors.create(Fixtures.doctor());
        Doctor other = doctors.create(Fixtures.doctor());
        Person person = Fixtures.person("Ana");
        Person stolen =
                new Person(person.name(), other.getPerson().cpf(), person.phone(), null, person.maritalStatus());

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(
                        new UpdateDoctorCommand(doctor.getId(), stolen, doctor.getCrm(), doctor.getSpecialty())));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void updateFailsForAMissingDoctor() {
        Doctor doctor = Fixtures.doctor();

        assertThrows(
                NotFoundException.class,
                () -> useCase.execute(new UpdateDoctorCommand(
                        DoctorID.unique(), doctor.getPerson(), doctor.getCrm(), doctor.getSpecialty())));
    }
}
