package br.udesc.ceavi.progii.avicena.domain.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentStatus.Action;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class AppointmentStatusTest {

    @Test
    void aDiagnosisMovesTheAppointmentFromScheduledToDiagnosed() {
        assertEquals(AppointmentStatus.SCHEDULED, AppointmentStatus.of(false));
        assertEquals(AppointmentStatus.DIAGNOSED, AppointmentStatus.of(true));
    }

    @Test
    void aScheduledAppointmentCanBeDiagnosedOrDeleted() {
        assertEquals(EnumSet.of(Action.DIAGNOSE, Action.DELETE), allowed(AppointmentStatus.SCHEDULED));
    }

    @Test
    void aDiagnosedAppointmentCanOnlyBePrescribed() {
        assertEquals(EnumSet.of(Action.PRESCRIBE), allowed(AppointmentStatus.DIAGNOSED));
    }

    @Test
    void aRefusedActionExplainsWhy() {
        assertEquals(
                "The appointment has no diagnosis yet",
                assertThrows(DomainException.class, () -> AppointmentStatus.SCHEDULED.require(Action.PRESCRIBE))
                        .getMessage());
        assertEquals(
                "The appointment already has a diagnosis",
                assertThrows(DomainException.class, () -> AppointmentStatus.DIAGNOSED.require(Action.DIAGNOSE))
                        .getMessage());
        assertEquals(
                "The appointment has a diagnosis; delete the diagnosis first",
                assertThrows(DomainException.class, () -> AppointmentStatus.DIAGNOSED.require(Action.DELETE))
                        .getMessage());
    }

    private static Set<Action> allowed(AppointmentStatus status) {
        return Arrays.stream(Action.values()).filter(status::allows).collect(Collectors.toSet());
    }
}
