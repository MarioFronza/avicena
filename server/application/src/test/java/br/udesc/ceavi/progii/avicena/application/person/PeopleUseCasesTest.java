package br.udesc.ceavi.progii.avicena.application.person;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.person.create.CreatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.create.DefaultCreatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.delete.DefaultDeletePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.get.DefaultGetPersonByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.list.DefaultListPeopleUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.list.PersonListOutput;
import br.udesc.ceavi.progii.avicena.application.person.update.DefaultUpdatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.update.UpdatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryPeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class PeopleUseCasesTest {

    private final InMemoryPeopleGateway<Patient, PatientID> patients = new InMemoryPeopleGateway<>();
    private final CreatePersonUseCase<Patient, PatientID> create =
            new DefaultCreatePersonUseCase<>(Patient.class, patients);
    private final UpdatePersonUseCase<Patient, PatientID> update =
            new DefaultUpdatePersonUseCase<>(Patient.class, patients);

    @Test
    void createStoresAValidPerson() {
        Patient patient = Fixtures.patient();

        PatientID id = create.execute(patient);

        assertEquals(patient, patients.findById(id).orElseThrow());
    }

    @Test
    void createRejectsInvalidDataWithEveryErrorAndNamesTheRole() {
        InMemoryPeopleGateway<Doctor, DoctorID> doctors = new InMemoryPeopleGateway<>();
        Doctor invalid = Doctor.newDoctor(new Person("", Cpf.of("1"), "", null, MaritalStatus.SINGLE), "", "");

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> new DefaultCreatePersonUseCase<>(Doctor.class, doctors).execute(invalid));

        assertEquals("Could not create the doctor", exception.getMessage());
        assertEquals(5, exception.getErrors().size());
        assertEquals(List.of(), doctors.all());
    }

    @Test
    void createRejectsACpfAlreadyRegistered() {
        Patient patient = patients.create(Fixtures.patient());

        NotificationException exception =
                assertThrows(NotificationException.class, () -> create.execute(Patient.newPatient(patient.person())));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void updateReplacesTheDataAndKeepsItsOwnCpf() {
        Patient patient = patients.create(Fixtures.patient());
        Patient renamed = new Patient(
                patient.id(), renamed(patient.person(), patient.person().cpf()));

        update.execute(renamed);

        assertEquals(renamed, patients.findById(patient.id()).orElseThrow());
    }

    @Test
    void updateRejectsTheCpfOfAnotherPerson() {
        Patient patient = patients.create(Fixtures.patient());
        Patient other = patients.create(Fixtures.patient());
        Patient stealing = new Patient(
                patient.id(), renamed(patient.person(), other.person().cpf()));

        NotificationException exception = assertThrows(NotificationException.class, () -> update.execute(stealing));

        assertEquals("Could not update the patient", exception.getMessage());
        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void updateFailsForAMissingPerson() {
        assertThrows(NotFoundException.class, () -> update.execute(Fixtures.patient()));
    }

    @Test
    void deleteRemovesAPersonWithoutAppointmentsAndIgnoresAMissingOne() {
        Patient patient = patients.create(Fixtures.patient());
        var delete = new DefaultDeletePersonUseCase<>(Patient.class, patients, id -> false);

        delete.execute(patient.id());
        delete.execute(PatientID.unique());

        assertEquals(List.of(), patients.all());
    }

    @Test
    void deleteRefusesAPersonWithAppointments() {
        Patient patient = patients.create(Fixtures.patient());
        var delete = new DefaultDeletePersonUseCase<>(Patient.class, patients, patient.id()::equals);

        DomainException exception = assertThrows(DomainException.class, () -> delete.execute(patient.id()));

        assertEquals("The patient has appointments and cannot be deleted", exception.getMessage());
        assertTrue(patients.findById(patient.id()).isPresent());
    }

    @Test
    void getFindsThePersonOrFails() {
        Patient patient = patients.create(Fixtures.patient());
        var get = new DefaultGetPersonByIdUseCase<>(Patient.class, patients);

        assertEquals(patient, get.execute(patient.id()));
        assertEquals(
                "Patient with ID " + patient.id() + " was not found",
                assertThrows(
                                NotFoundException.class,
                                () -> new DefaultGetPersonByIdUseCase<>(
                                                Patient.class, new InMemoryPeopleGateway<Patient, PatientID>())
                                        .execute(patient.id()))
                        .getMessage());
    }

    @Test
    void listReturnsOnePageWithFormattedCpfs() {
        patients.create(Fixtures.patient());
        Patient second = patients.create(Fixtures.patient());
        patients.create(Fixtures.patient());

        Pagination<PersonListOutput> page = new DefaultListPeopleUseCase(patients).execute(new SearchQuery(1, 1, ""));

        assertEquals(3, page.total());
        assertEquals(List.of(PersonListOutput.from(second)), page.items());
        assertEquals(second.person().cpf().formatted(), page.items().getFirst().cpf());
    }

    private static Person renamed(Person person, Cpf cpf) {
        return new Person("Renamed", cpf, "1234", null, person.maritalStatus());
    }
}
