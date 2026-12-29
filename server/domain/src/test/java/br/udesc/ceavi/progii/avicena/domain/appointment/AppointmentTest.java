package br.udesc.ceavi.progii.avicena.domain.appointment;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.util.List;
import org.junit.jupiter.api.Test;

class AppointmentTest {

    @Test
    void newAppointmentIsValid() {
        assertEquals(List.of(), errorsOf(Fixtures.appointment(PatientID.unique(), DoctorID.unique())));
    }

    @Test
    void aNurseAloneCanAttend() {
        Appointment appointment = Appointment.newAppointment(
                new Schedule(Fixtures.MORNING, PatientID.unique(), null, NurseID.unique(), UrgencyStatus.URGENT, null));

        assertEquals(List.of(), errorsOf(appointment));
    }

    @Test
    void validateRequiresTimePatientAttendantAndUrgency() {
        Appointment appointment = Appointment.newAppointment(new Schedule(null, null, null, null, null, null));

        assertEquals(
                List.of(
                        "scheduledAt must not be empty",
                        "patient must not be empty",
                        "doctor or a nurse must attend the appointment",
                        "urgency must not be empty"),
                errorsOf(appointment));
    }

    @Test
    void updateReplacesTheSchedule() {
        Appointment appointment = Fixtures.appointment(PatientID.unique(), DoctorID.unique());
        Schedule schedule = Fixtures.schedule(PatientID.unique(), DoctorID.unique());

        appointment.update(schedule);

        assertEquals(schedule.patientId(), appointment.getPatientId());
        assertEquals(schedule.doctorId(), appointment.getDoctorId());
    }
}
