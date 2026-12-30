package br.udesc.ceavi.progii.avicena.domain.doctor;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import java.util.List;
import org.junit.jupiter.api.Test;

class DoctorTest {

    @Test
    void newDoctorIsValid() {
        assertEquals(List.of(), errorsOf(Fixtures.doctor()));
    }

    @Test
    void validateRequiresCrmAndSpecialty() {
        Doctor doctor = Doctor.newDoctor(Fixtures.person("Bruno"), " ", null);

        assertEquals(List.of("crm must not be blank", "specialty must not be blank"), errorsOf(doctor));
    }

    @Test
    void validateLimitsTheCrmLength() {
        Doctor doctor = Doctor.newDoctor(Fixtures.person("Bruno"), "1".repeat(256), "Cardiology");

        assertEquals(List.of("crm must have at most 255 characters"), errorsOf(doctor));
    }
}
