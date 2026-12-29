package br.udesc.ceavi.progii.avicena.infrastructure.person;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.ADDRESSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PEOPLE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.DoctorPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.nurse.NursePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import br.udesc.ceavi.progii.avicena.infrastructure.receptionist.ReceptionistPostgresGateway;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class PeoplePostgresGatewayTest {

    record Role<T extends PersonRole<ID>, ID extends Identifier>(
            String name,
            Function<DSLContext, PeopleGateway<T, ID>> gateway,
            Supplier<T> fresh,
            UnaryOperator<T> change) {

        @Override
        public String toString() {
            return name;
        }
    }

    private final DSLContext dsl = TestDatabase.dsl();
    private final PeopleGateway<Patient, PatientID> patients = PatientPostgresGateway.using(dsl);

    static Stream<Role<?, ?>> roles() {
        return Stream.of(
                new Role<>(
                        "patient",
                        PatientPostgresGateway::using,
                        Fixtures::patient,
                        patient -> new Patient(patient.id(), withoutAddress("Changed"))),
                new Role<>(
                        "doctor",
                        DoctorPostgresGateway::using,
                        Fixtures::doctor,
                        doctor -> new Doctor(doctor.id(), withoutAddress("Changed"), "CRM-NEW", "Neurology")),
                new Role<>(
                        "nurse",
                        NursePostgresGateway::using,
                        Fixtures::nurse,
                        nurse -> new Nurse(nurse.id(), withoutAddress("Changed"), "Bachelor", 40)),
                new Role<>(
                        "receptionist",
                        ReceptionistPostgresGateway::using,
                        Fixtures::receptionist,
                        receptionist -> new Receptionist(
                                receptionist.id(),
                                withoutAddress("Changed"),
                                new Employment(30, new BigDecimal("1000.50"), 2, "999"))));
    }

    @ParameterizedTest
    @MethodSource("roles")
    void everyRoleKeepsItsColumnsThroughCreateAndUpdate(Role<?, ?> role) {
        roundTrip(role);
    }

    @Test
    void updateAddsAnAddressToAPersonWithoutOne() {
        Patient patient = patients.create(new Patient(PatientID.unique(), withoutAddress("Ana")));
        Patient withAddress = new Patient(patient.id(), Fixtures.person("Ana"));

        patients.update(withAddress);

        assertEquals(withAddress, patients.findById(patient.id()).orElseThrow());
    }

    @Test
    void updateFailsForAMissingRecord() {
        assertThrows(NotFoundException.class, () -> patients.update(Fixtures.patient()));
    }

    @Test
    void deleteRemovesThePersonAndTheAddress() {
        Patient patient = patients.create(Fixtures.patient());

        patients.deleteById(patient.id());
        patients.deleteById(PatientID.unique());

        assertTrue(patients.findById(patient.id()).isEmpty());
        assertEquals(0, dsl.fetchCount(PEOPLE));
        assertEquals(0, dsl.fetchCount(ADDRESSES));
    }

    @Test
    void findByCpfAndFindAllById() {
        Patient ana = patients.create(Fixtures.patient());
        Patient bia = patients.create(Fixtures.patient());

        assertEquals(ana, patients.findByCpf(ana.person().cpf()).orElseThrow());
        assertEquals(Set.of(ana, bia), Set.copyOf(patients.findAllById(List.of(ana.id(), bia.id()))));
        assertEquals(List.of(), patients.findAllById(List.of()));
    }

    @Test
    void findAllSearchesByNameOrCpfAndPages() {
        Patient bruna = patients.create(new Patient(PatientID.unique(), Fixtures.person("Bruna")));
        Patient ana = patients.create(new Patient(PatientID.unique(), Fixtures.person("Ana")));
        patients.create(new Patient(PatientID.unique(), Fixtures.person("Carlos")));

        Pagination<Patient> firstPage = patients.findAll(new SearchQuery(0, 2, ""));

        assertEquals(3, firstPage.total());
        assertEquals(List.of(ana, bruna), firstPage.items());
        assertEquals(
                List.of(bruna), patients.findAll(new SearchQuery(0, 10, "BRU")).items());
        assertEquals(
                List.of(ana),
                patients.findAll(new SearchQuery(0, 10, ana.person().cpf().formatted()))
                        .items());
    }

    @Test
    void aCpfBelongsToOnePersonAcrossEveryRole() {
        Patient patient = patients.create(Fixtures.patient());
        Nurse nurse = new Nurse(Fixtures.nurse().id(), patient.person(), "Technician", 10);

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> NursePostgresGateway.using(dsl).create(nurse));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void aCrmBelongsToOneDoctor() {
        PeopleGateway<Doctor, DoctorID> doctors = DoctorPostgresGateway.using(dsl);
        Doctor doctor = doctors.create(Fixtures.doctor());
        Doctor twin = Doctor.newDoctor(Fixtures.person("Twin"), doctor.crm(), "Cardiology");

        NotificationException exception = assertThrows(NotificationException.class, () -> doctors.create(twin));

        assertEquals(List.of(new Error("crm", "is already registered")), exception.getErrors());
    }

    private <T extends PersonRole<ID>, ID extends Identifier> void roundTrip(Role<T, ID> role) {
        PeopleGateway<T, ID> gateway = role.gateway().apply(dsl);
        T created = gateway.create(role.fresh().get());
        assertEquals(created, gateway.findById(created.id()).orElseThrow());

        T changed = role.change().apply(created);
        gateway.update(changed);

        assertEquals(changed, gateway.findById(created.id()).orElseThrow());
        assertEquals(0, dsl.fetchCount(ADDRESSES));
    }

    private static Person withoutAddress(String name) {
        Person person = Fixtures.person(name);
        return new Person(person.name(), person.cpf(), person.phone(), null, person.maritalStatus());
    }
}
