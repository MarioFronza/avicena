package br.udesc.ceavi.progii.avicena.infrastructure.patient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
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
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import java.util.List;
import java.util.Set;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;

@IntegrationTest
class PatientPostgresGatewayTest {

    private final DSLContext dsl = TestDatabase.dsl();
    private final PatientPostgresGateway patients = new PatientPostgresGateway(dsl);

    @Test
    void createKeepsTheIdentityAndEveryField() {
        Patient patient = Fixtures.patient();

        patients.create(patient);

        assertSame(patient, patients.findById(patient.getId()).orElseThrow());
    }

    @Test
    void updateReplacesThePersonAndDropsARemovedAddress() {
        Patient patient = patients.create(Fixtures.patient());
        Person person = new Person("Renamed", patient.getPerson().cpf(), "1234", null, MaritalStatus.WIDOWED);

        patients.update(Patient.with(patient.getId(), person));

        Patient stored = patients.findById(patient.getId()).orElseThrow();
        assertEquals(person, stored.getPerson());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void updateAddsAnAddressToAPersonWithoutOne() {
        Patient patient = Fixtures.patient();
        Person withoutAddress = new Person("Ana", patient.getPerson().cpf(), "1", null, MaritalStatus.SINGLE);
        patients.create(Patient.with(patient.getId(), withoutAddress));

        patients.update(Patient.with(patient.getId(), patient.getPerson()));

        assertEquals(
                patient.getPerson(),
                patients.findById(patient.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateFailsForAMissingRecord() {
        assertThrows(NotFoundException.class, () -> patients.update(Fixtures.patient()));
    }

    @Test
    void deleteRemovesThePersonAndTheAddress() {
        Patient patient = patients.create(Fixtures.patient());

        patients.deleteById(patient.getId());
        patients.deleteById(PatientID.unique());

        assertTrue(patients.findById(patient.getId()).isEmpty());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("people")));
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void findByCpfAndFindAllById() {
        Patient patient = patients.create(Fixtures.patient());
        Patient other = patients.create(Fixtures.patient());

        assertEquals(
                patient.getId(),
                patients.findByCpf(patient.getPerson().cpf()).orElseThrow().getId());
        assertTrue(patients.findByCpf(Cpf.of("52998224725")).isEmpty());
        assertEquals(
                Set.of(patient.getId(), other.getId()),
                Set.copyOf(patients.findAllById(List.of(patient.getId(), other.getId(), PatientID.unique())).stream()
                        .map(Patient::getId)
                        .toList()));
        assertEquals(List.of(), patients.findAllById(List.of()));
    }

    @Test
    void findAllSearchesByNameOrCpfAndPages() {
        Patient bruna = patients.create(with(Fixtures.person("Bruna")));
        Patient ana = patients.create(with(Fixtures.person("Ana")));
        patients.create(with(Fixtures.person("Carlos")));

        Pagination<Patient> firstPage = patients.findAll(new SearchQuery(0, 2, ""));
        Pagination<Patient> byName = patients.findAll(new SearchQuery(0, 10, "BRU"));
        Pagination<Patient> byCpf =
                patients.findAll(new SearchQuery(0, 10, ana.getPerson().cpf().formatted()));

        assertEquals(3, firstPage.total());
        assertEquals(List.of(ana, bruna), firstPage.items());
        assertEquals(List.of(bruna), byName.items());
        assertEquals(List.of(ana), byCpf.items());
    }

    @Test
    void aCpfBelongsToOnePersonAcrossEveryRole() {
        Patient patient = patients.create(Fixtures.patient());
        PatientPostgresGateway patients = new PatientPostgresGateway(dsl);
        var duplicate = Patient.newPatient(patient.getPerson());

        NotificationException exception = assertThrows(NotificationException.class, () -> patients.create(duplicate));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    private static Patient with(Person person) {
        return Patient.with(PatientID.unique(), person);
    }

    private static void assertSame(Patient expected, Patient actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getPerson(), actual.getPerson());
    }
}
