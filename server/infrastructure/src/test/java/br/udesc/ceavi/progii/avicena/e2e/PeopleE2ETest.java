package br.udesc.ceavi.progii.avicena.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.ApiException.Kind;
import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.api.person.AddressData;
import br.udesc.ceavi.progii.avicena.api.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistRequest;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@IntegrationTest
class PeopleE2ETest {

    private final AvicenaApi api = E2E.api();

    @Test
    void aPatientGoesThroughItsWholeLifecycle() {
        String id = api.patients().create(new PatientRequest(E2E.person("Ana Patient", "52998224725")));

        PatientResponse created = api.patients().get(id);
        assertEquals("529.982.247-25", created.person().cpf());
        assertEquals("100", created.person().address().number());
        assertEquals(null, created.person().address().complement());

        PersonData renamed = new PersonData("Ana Maria", "529.982.247-25", "1", MaritalStatus.SINGLE, null);
        api.patients().update(id, new PatientRequest(renamed));
        assertEquals(new PatientResponse(id, renamed), api.patients().get(id));

        Page<PersonSummary> page = api.patients().list(0, 10, "maria");
        assertEquals(List.of(new PersonSummary(id, "Ana Maria", "529.982.247-25", "1")), page.items());

        api.patients().delete(id);
        ApiException missing =
                assertThrows(ApiException.class, () -> api.patients().get(id));
        assertEquals(Kind.NOT_FOUND, missing.kind());
    }

    @Test
    void invalidInputComesBackFieldByField() {
        PersonData person =
                new PersonData("", "123", "", null, new AddressData("", "twelve", null, null, "Florianopolis", null));

        ApiException parse =
                assertThrows(ApiException.class, () -> api.patients().create(new PatientRequest(person)));
        assertEquals(Kind.INVALID, parse.kind());
        assertEquals(List.of(new FieldError("number", "must be a whole number")), parse.errors());

        PersonData fixedNumber = new PersonData("", "123", "", null, new AddressData("", "12", null, null, "X", null));
        ApiException invalid =
                assertThrows(ApiException.class, () -> api.patients().create(new PatientRequest(fixedNumber)));
        assertEquals(
                List.of("name", "cpf", "phone", "maritalStatus", "street"),
                invalid.errors().stream().map(FieldError::field).toList());
    }

    @Test
    void aCpfIsUniqueAcrossRoles() {
        api.patients().create(new PatientRequest(E2E.person("Ana", "52998224725")));

        ApiException duplicate = assertThrows(
                ApiException.class,
                () -> api.nurses().create(new NurseRequest(E2E.person("Ana", "52998224725"), "Technician", "10")));

        assertEquals(List.of(new FieldError("cpf", "is already registered")), duplicate.errors());
    }

    @Test
    void doctorsHaveAUniqueCrm() {
        api.doctors().create(new DoctorRequest(E2E.person("Bruno", "11144477735"), "CRM-1", "Cardiology"));

        ApiException duplicate = assertThrows(
                ApiException.class,
                () -> api.doctors().create(new DoctorRequest(E2E.person("Bia", "39053344705"), "CRM-1", "Cardiology")));

        assertEquals(List.of(new FieldError("crm", "is already registered")), duplicate.errors());
    }

    @Test
    void receptionistNumbersAreParsedFromTheForm() {
        String id = api.receptionists()
                .create(new ReceptionistRequest(E2E.person("Davi", "52998224725"), "40", "3500,50", "2", "123"));

        ReceptionistResponse receptionist = api.receptionists().get(id);
        assertEquals("3500.50", receptionist.salary());

        ApiException invalid = assertThrows(
                ApiException.class,
                () -> api.receptionists()
                        .create(new ReceptionistRequest(E2E.person("Eva", "11144477735"), "x", "y", "-1", "")));
        assertEquals(
                List.of(
                        new FieldError("workHours", "must be a whole number"),
                        new FieldError("salary", "must be a number")),
                invalid.errors());
    }

    @Test
    void anUnknownIdIsNotFound() {
        ApiException missing = assertThrows(
                ApiException.class, () -> api.doctors().get(UUID.randomUUID().toString()));

        assertEquals(Kind.NOT_FOUND, missing.kind());
        assertTrue(missing.getMessage().startsWith("Doctor with ID"));
    }
}
