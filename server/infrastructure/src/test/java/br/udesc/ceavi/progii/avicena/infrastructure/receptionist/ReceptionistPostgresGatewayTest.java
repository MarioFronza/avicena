package br.udesc.ceavi.progii.avicena.infrastructure.receptionist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;

@IntegrationTest
class ReceptionistPostgresGatewayTest {

    private final DSLContext dsl = TestDatabase.dsl();
    private final ReceptionistPostgresGateway receptionists = new ReceptionistPostgresGateway(dsl);

    @Test
    void createKeepsTheIdentityAndEveryField() {
        Receptionist receptionist = Fixtures.receptionist();

        receptionists.create(receptionist);

        assertSame(receptionist, receptionists.findById(receptionist.getId()).orElseThrow());
    }

    @Test
    void updateReplacesThePersonAndDropsARemovedAddress() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());
        Person person = new Person("Renamed", receptionist.getPerson().cpf(), "1234", null, MaritalStatus.WIDOWED);

        receptionists.update(Receptionist.with(
                receptionist.getId(), person, new Employment(20, new BigDecimal("1500.50"), 0, "999")));

        Receptionist stored = receptionists.findById(receptionist.getId()).orElseThrow();
        assertEquals(person, stored.getPerson());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void updateAddsAnAddressToAPersonWithoutOne() {
        Receptionist receptionist = Fixtures.receptionist();
        Person withoutAddress = new Person("Ana", receptionist.getPerson().cpf(), "1", null, MaritalStatus.SINGLE);
        receptionists.create(Receptionist.with(
                receptionist.getId(), withoutAddress, new Employment(20, new BigDecimal("1500.50"), 0, "999")));

        receptionists.update(Receptionist.with(
                receptionist.getId(),
                receptionist.getPerson(),
                new Employment(20, new BigDecimal("1500.50"), 0, "999")));

        assertEquals(
                receptionist.getPerson(),
                receptionists.findById(receptionist.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateFailsForAMissingRecord() {
        assertThrows(NotFoundException.class, () -> receptionists.update(Fixtures.receptionist()));
    }

    @Test
    void deleteRemovesThePersonAndTheAddress() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());

        receptionists.deleteById(receptionist.getId());
        receptionists.deleteById(ReceptionistID.unique());

        assertTrue(receptionists.findById(receptionist.getId()).isEmpty());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("people")));
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("addresses")));
    }

    @Test
    void findByCpfAndFindAllById() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());
        Receptionist other = receptionists.create(Fixtures.receptionist());

        assertEquals(
                receptionist.getId(),
                receptionists
                        .findByCpf(receptionist.getPerson().cpf())
                        .orElseThrow()
                        .getId());
        assertTrue(receptionists.findByCpf(Cpf.of("52998224725")).isEmpty());
        assertEquals(
                Set.of(receptionist.getId(), other.getId()),
                Set.copyOf(
                        receptionists
                                .findAllById(List.of(receptionist.getId(), other.getId(), ReceptionistID.unique()))
                                .stream()
                                .map(Receptionist::getId)
                                .toList()));
        assertEquals(List.of(), receptionists.findAllById(List.of()));
    }

    @Test
    void findAllSearchesByNameOrCpfAndPages() {
        Receptionist bruna = receptionists.create(with(Fixtures.person("Bruna")));
        Receptionist ana = receptionists.create(with(Fixtures.person("Ana")));
        receptionists.create(with(Fixtures.person("Carlos")));

        Pagination<Receptionist> firstPage = receptionists.findAll(new SearchQuery(0, 2, ""));
        Pagination<Receptionist> byName = receptionists.findAll(new SearchQuery(0, 10, "BRU"));
        Pagination<Receptionist> byCpf = receptionists.findAll(
                new SearchQuery(0, 10, ana.getPerson().cpf().formatted()));

        assertEquals(3, firstPage.total());
        assertEquals(List.of(ana, bruna), firstPage.items());
        assertEquals(List.of(bruna), byName.items());
        assertEquals(List.of(ana), byCpf.items());
    }

    @Test
    void aCpfBelongsToOnePersonAcrossEveryRole() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());
        PatientPostgresGateway patients = new PatientPostgresGateway(dsl);
        var duplicate = Patient.newPatient(receptionist.getPerson());

        NotificationException exception = assertThrows(NotificationException.class, () -> patients.create(duplicate));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    private static Receptionist with(Person person) {
        return Receptionist.with(
                ReceptionistID.unique(), person, new Employment(20, new BigDecimal("1500.50"), 0, "999"));
    }

    private static void assertSame(Receptionist expected, Receptionist actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getPerson(), actual.getPerson());
        assertEquals(expected.getEmployment(), actual.getEmployment());
    }
}
