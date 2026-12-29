package br.udesc.ceavi.progii.avicena.infrastructure.nurse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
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
class NursePostgresGatewayTest {

    private final DSLContext dsl = TestDatabase.dsl();
    private final NursePostgresGateway nurses = new NursePostgresGateway(dsl);

    @Test
    void createKeepsTheIdentityAndEveryField() {
        Nurse nurse = Fixtures.nurse();

        nurses.create(nurse);

        assertSame(nurse, nurses.findById(nurse.getId()).orElseThrow());
    }

    @Test
    void updateReplacesThePersonAndDropsARemovedAddress() {
        Nurse nurse = nurses.create(Fixtures.nurse());
        Person person = new Person("Renamed", nurse.getPerson().cpf(), "1234", null, MaritalStatus.WIDOWED);

        nurses.update(Nurse.with(nurse.getId(), person, "Specialist", 250));

        Nurse stored = nurses.findById(nurse.getId()).orElseThrow();
        assertEquals(person, stored.getPerson());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void updateAddsAnAddressToAPersonWithoutOne() {
        Nurse nurse = Fixtures.nurse();
        Person withoutAddress = new Person("Ana", nurse.getPerson().cpf(), "1", null, MaritalStatus.SINGLE);
        nurses.create(Nurse.with(nurse.getId(), withoutAddress, "Specialist", 250));

        nurses.update(Nurse.with(nurse.getId(), nurse.getPerson(), "Specialist", 250));

        assertEquals(
                nurse.getPerson(), nurses.findById(nurse.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateFailsForAMissingRecord() {
        assertThrows(NotFoundException.class, () -> nurses.update(Fixtures.nurse()));
    }

    @Test
    void deleteRemovesThePersonAndTheAddress() {
        Nurse nurse = nurses.create(Fixtures.nurse());

        nurses.deleteById(nurse.getId());
        nurses.deleteById(NurseID.unique());

        assertTrue(nurses.findById(nurse.getId()).isEmpty());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("people")));
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void findByCpfAndFindAllById() {
        Nurse nurse = nurses.create(Fixtures.nurse());
        Nurse other = nurses.create(Fixtures.nurse());

        assertEquals(
                nurse.getId(),
                nurses.findByCpf(nurse.getPerson().cpf()).orElseThrow().getId());
        assertTrue(nurses.findByCpf(Cpf.of("52998224725")).isEmpty());
        assertEquals(
                Set.of(nurse.getId(), other.getId()),
                Set.copyOf(nurses.findAllById(List.of(nurse.getId(), other.getId(), NurseID.unique())).stream()
                        .map(Nurse::getId)
                        .toList()));
        assertEquals(List.of(), nurses.findAllById(List.of()));
    }

    @Test
    void findAllSearchesByNameOrCpfAndPages() {
        Nurse bruna = nurses.create(with(Fixtures.person("Bruna")));
        Nurse ana = nurses.create(with(Fixtures.person("Ana")));
        nurses.create(with(Fixtures.person("Carlos")));

        Pagination<Nurse> firstPage = nurses.findAll(new SearchQuery(0, 2, ""));
        Pagination<Nurse> byName = nurses.findAll(new SearchQuery(0, 10, "BRU"));
        Pagination<Nurse> byCpf =
                nurses.findAll(new SearchQuery(0, 10, ana.getPerson().cpf().formatted()));

        assertEquals(3, firstPage.total());
        assertEquals(List.of(ana, bruna), firstPage.items());
        assertEquals(List.of(bruna), byName.items());
        assertEquals(List.of(ana), byCpf.items());
    }

    @Test
    void aCpfBelongsToOnePersonAcrossEveryRole() {
        Nurse nurse = nurses.create(Fixtures.nurse());
        PatientPostgresGateway patients = new PatientPostgresGateway(dsl);
        var duplicate = Patient.newPatient(nurse.getPerson());

        NotificationException exception = assertThrows(NotificationException.class, () -> patients.create(duplicate));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    private static Nurse with(Person person) {
        return Nurse.with(NurseID.unique(), person, "Specialist", 250);
    }

    private static void assertSame(Nurse expected, Nurse actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getPerson(), actual.getPerson());
        assertEquals(expected.getQualification(), actual.getQualification());
        assertEquals(expected.getTrainingHours(), actual.getTrainingHours());
    }
}
