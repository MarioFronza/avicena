package br.udesc.ceavi.progii.avicena.application.nurse.delete;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryAppointmentGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryNurseGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import org.junit.jupiter.api.Test;

class DeleteNurseUseCaseTest {

    private final InMemoryNurseGateway nurses = new InMemoryNurseGateway();
    private final InMemoryAppointmentGateway appointments = new InMemoryAppointmentGateway();
    private final DeleteNurseUseCase useCase = new DefaultDeleteNurseUseCase(nurses, appointments);

    @Test
    void deleteRemovesTheNurse() {
        Nurse nurse = nurses.create(Fixtures.nurse());

        useCase.execute(nurse.getId());

        assertTrue(nurses.findById(nurse.getId()).isEmpty());
    }

    @Test
    void deleteIgnoresAMissingNurse() {
        useCase.execute(NurseID.unique());

        assertEquals(0, nurses.all().size());
    }

    @Test
    void deleteRefusesANurseWithAppointments() {
        Nurse nurse = nurses.create(Fixtures.nurse());
        Appointment appointment = Appointment.newAppointment(
                new Schedule(Fixtures.MORNING, PatientID.unique(), null, nurse.getId(), UrgencyStatus.URGENT, null));
        appointments.create(appointment);

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(nurse.getId()));

        assertEquals("The nurse has appointments and cannot be deleted", exception.getMessage());
        assertTrue(nurses.findById(nurse.getId()).isPresent());
    }
}
