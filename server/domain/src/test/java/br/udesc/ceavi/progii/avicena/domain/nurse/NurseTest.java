package br.udesc.ceavi.progii.avicena.domain.nurse;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import java.util.List;
import org.junit.jupiter.api.Test;

class NurseTest {

    @Test
    void newNurseIsValid() {
        assertEquals(List.of(), errorsOf(Fixtures.nurse()));
    }

    @Test
    void validateRequiresQualificationAndTrainingHours() {
        Nurse nurse = Nurse.newNurse(Fixtures.person("Carla"), "", null);

        assertEquals(List.of("qualification must not be blank", "trainingHours must not be empty"), errorsOf(nurse));
    }

    @Test
    void validateRejectsNegativeTrainingHours() {
        Nurse nurse = Nurse.newNurse(Fixtures.person("Carla"), "Technician", -1);

        assertEquals(List.of("trainingHours must not be negative"), errorsOf(nurse));
    }
}
