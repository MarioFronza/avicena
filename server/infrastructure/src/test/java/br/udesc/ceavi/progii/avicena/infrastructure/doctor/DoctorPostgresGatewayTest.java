package br.udesc.ceavi.progii.avicena.infrastructure.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import java.util.List;
import java.util.Set;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;

@IntegrationTest
class DoctorPostgresGatewayTest {

    private final DSLContext dsl = TestDatabase.dsl();
    private final DoctorPostgresGateway doctors = new DoctorPostgresGateway(dsl);

    @Test
    void createKeepsTheIdentityAndEveryField() {
        Doctor doctor = Fixtures.doctor();

        doctors.create(doctor);

        assertSame(doctor, doctors.findById(doctor.getId()).orElseThrow());
    }

    @Test
    void updateReplacesThePersonAndDropsARemovedAddress() {
        Doctor doctor = doctors.create(Fixtures.doctor());
        Person person = new Person("Renamed", doctor.getPerson().cpf(), "1234", null, MaritalStatus.WIDOWED);

        doctors.update(Doctor.with(doctor.getId(), person, "CRM-NEW", "Neurology"));

        Doctor stored = doctors.findById(doctor.getId()).orElseThrow();
        assertEquals(person, stored.getPerson());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void updateAddsAnAddressToAPersonWithoutOne() {
        Doctor doctor = Fixtures.doctor();
        Person withoutAddress = new Person("Ana", doctor.getPerson().cpf(), "1", null, MaritalStatus.SINGLE);
        doctors.create(Doctor.with(doctor.getId(), withoutAddress, "CRM-NEW", "Neurology"));

        doctors.update(Doctor.with(doctor.getId(), doctor.getPerson(), "CRM-NEW", "Neurology"));

        assertEquals(
                doctor.getPerson(),
                doctors.findById(doctor.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateFailsForAMissingRecord() {
        assertThrows(NotFoundException.class, () -> doctors.update(Fixtures.doctor()));
    }

    @Test
    void deleteRemovesThePersonAndTheAddress() {
        Doctor doctor = doctors.create(Fixtures.doctor());

        doctors.deleteById(doctor.getId());
        doctors.deleteById(DoctorID.unique());

        assertTrue(doctors.findById(doctor.getId()).isEmpty());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("people")));
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void findByCpfAndFindAllById() {
        Doctor doctor = doctors.create(Fixtures.doctor());
        Doctor other = doctors.create(Fixtures.doctor());

        assertEquals(
                doctor.getId(),
                doctors.findByCpf(doctor.getPerson().cpf()).orElseThrow().getId());
        assertTrue(doctors.findByCpf(Cpf.of("52998224725")).isEmpty());
        assertEquals(
                Set.of(doctor.getId(), other.getId()),
                Set.copyOf(doctors.findAllById(List.of(doctor.getId(), other.getId(), DoctorID.unique())).stream()
                        .map(Doctor::getId)
                        .toList()));
        assertEquals(List.of(), doctors.findAllById(List.of()));
    }

    @Test
    void findAllSearchesByNameOrCpfAndPages() {
        Doctor bruna = doctors.create(with(Fixtures.person("Bruna")));
        Doctor ana = doctors.create(with(Fixtures.person("Ana")));
        doctors.create(with(Fixtures.person("Carlos")));

        Pagination<Doctor> firstPage = doctors.findAll(new SearchQuery(0, 2, ""));
        Pagination<Doctor> byName = doctors.findAll(new SearchQuery(0, 10, "BRU"));
        Pagination<Doctor> byCpf =
                doctors.findAll(new SearchQuery(0, 10, ana.getPerson().cpf().formatted()));

        assertEquals(3, firstPage.total());
        assertEquals(List.of(ana, bruna), firstPage.items());
        assertEquals(List.of(bruna), byName.items());
        assertEquals(List.of(ana), byCpf.items());
    }

    @Test
    void aCpfBelongsToOnePersonAcrossEveryRole() {
        Doctor doctor = doctors.create(Fixtures.doctor());
        PatientPostgresGateway patients = new PatientPostgresGateway(dsl);
        var duplicate = Patient.newPatient(doctor.getPerson());

        NotificationException exception = assertThrows(NotificationException.class, () -> patients.create(duplicate));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    private static Doctor with(Person person) {
        return Doctor.with(DoctorID.unique(), person, "CRM-" + person.cpf().value(), "Neurology");
    }

    private static void assertSame(Doctor expected, Doctor actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getPerson(), actual.getPerson());
        assertEquals(expected.getCrm(), actual.getCrm());
        assertEquals(expected.getSpecialty(), actual.getSpecialty());
    }
}
