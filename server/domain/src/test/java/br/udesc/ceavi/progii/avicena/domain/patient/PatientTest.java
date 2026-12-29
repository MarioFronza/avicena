package br.udesc.ceavi.progii.avicena.domain.patient;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.person.Address;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import java.util.List;
import org.junit.jupiter.api.Test;

class PatientTest {

    @Test
    void newPatientIsValid() {
        assertEquals(List.of(), errorsOf(Fixtures.patient()));
    }

    @Test
    void newPatientsGetDistinctIdentities() {
        assertNotEquals(Fixtures.patient().id(), Fixtures.patient().id());
    }

    @Test
    void validateCollectsEveryPersonalDataError() {
        Patient patient = Patient.newPatient(new Person(" ", Cpf.of("123"), "", null, null));

        assertEquals(
                List.of(
                        "name must not be blank",
                        "cpf must be a valid CPF",
                        "phone must not be blank",
                        "maritalStatus must not be empty"),
                errorsOf(patient));
    }

    @Test
    void validateChecksTheAddressWhenThereIsOne() {
        Person person = Fixtures.person("Ana");
        Address address = new Address("", -1, null, null, " ", null);

        Patient patient = Patient.newPatient(
                new Person(person.name(), person.cpf(), person.phone(), address, MaritalStatus.MARRIED));

        assertEquals(
                List.of("street must not be blank", "number must not be negative", "city must not be blank"),
                errorsOf(patient));
    }
}
