package br.udesc.ceavi.progii.avicena.domain.receptionist;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReceptionistTest {

    @Test
    void newReceptionistIsValid() {
        assertEquals(List.of(), errorsOf(Fixtures.receptionist()));
    }

    @Test
    void validateRejectsNegativeNumbers() {
        Receptionist receptionist = Receptionist.newReceptionist(
                Fixtures.person("Davi"), new Employment(-1, new BigDecimal("-0.01"), -2, "123"));

        assertEquals(
                List.of(
                        "workHours must not be negative",
                        "salary must not be negative",
                        "overtimeHours must not be negative"),
                errorsOf(receptionist));
    }

    @Test
    void validateRequiresEveryEmploymentField() {
        Receptionist receptionist =
                Receptionist.newReceptionist(Fixtures.person("Davi"), new Employment(null, null, null, null));

        assertEquals(
                List.of(
                        "workHours must not be empty",
                        "salary must not be empty",
                        "overtimeHours must not be empty",
                        "laborCardNumber must not be blank"),
                errorsOf(receptionist));
    }

    @Test
    void validateLimitsTheLaborCardNumberLength() {
        Receptionist receptionist = Receptionist.newReceptionist(
                Fixtures.person("Davi"), new Employment(40, BigDecimal.TEN, 0, "1".repeat(21)));

        assertEquals(List.of("laborCardNumber must have at most 20 characters"), errorsOf(receptionist));
    }
}
