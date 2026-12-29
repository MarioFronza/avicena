package br.udesc.ceavi.progii.avicena.infrastructure.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.DoctorPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.nurse.NursePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import java.util.List;
import org.junit.jupiter.api.Test;

@IntegrationTest
class AppointmentPostgresGatewayTest {

    private final AppointmentPostgresGateway appointments = new AppointmentPostgresGateway(TestDatabase.dsl());
    private final Patient patient = new PatientPostgresGateway(TestDatabase.dsl()).create(Fixtures.patient());
    private final Doctor doctor = new DoctorPostgresGateway(TestDatabase.dsl()).create(Fixtures.doctor());
    private final Nurse nurse = new NursePostgresGateway(TestDatabase.dsl()).create(Fixtures.nurse());

    @Test
    void createKeepsTheScheduleAndAttendees() {
        Appointment appointment = Appointment.newAppointment(new Schedule(
                Fixtures.MORNING, patient.getId(), doctor.getId(), nurse.getId(), UrgencyStatus.EMERGENCY, "Pain"));

        appointments.create(appointment);

        assertEquals(
                appointment.getSchedule(),
                appointments.findById(appointment.getId()).orElseThrow().getSchedule());
    }

    @Test
    void updateReschedulesAndChangesAttendees() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));
        Schedule schedule = new Schedule(
                Fixtures.MORNING.plusDays(2), patient.getId(), null, nurse.getId(), UrgencyStatus.URGENT, null);

        appointments.update(Appointment.with(appointment.getId(), schedule));

        assertEquals(
                schedule,
                appointments.findById(appointment.getId()).orElseThrow().getSchedule());
    }

    @Test
    void updateFailsForAMissingAppointment() {
        assertThrows(
                NotFoundException.class,
                () -> appointments.update(Fixtures.appointment(patient.getId(), doctor.getId())));
    }

    @Test
    void findByDateAndPatientOrderByTime() {
        Appointment late = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusHours(5), patient.getId(), doctor.getId(), null, UrgencyStatus.URGENT, null)));
        Appointment early = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));
        Appointment tomorrow = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusDays(1), patient.getId(), doctor.getId(), null, UrgencyStatus.URGENT, null)));

        assertEquals(List.of(early, late), appointments.findByDate(Fixtures.MORNING.toLocalDate()));
        assertEquals(List.of(early, late, tomorrow), appointments.findByPatient(patient.getId()));
        assertEquals(List.of(), appointments.findByPatient(PatientID.unique()));
    }

    @Test
    void existsByAttendee() {
        appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));

        assertTrue(appointments.existsByPatient(patient.getId()));
        assertTrue(appointments.existsByDoctor(doctor.getId()));
        assertFalse(appointments.existsByNurse(nurse.getId()));
        assertFalse(appointments.existsByDoctor(DoctorID.unique()));
        assertFalse(appointments.existsByNurse(NurseID.unique()));
    }

    @Test
    void deleteRemovesTheAppointment() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));

        appointments.deleteById(appointment.getId());
        appointments.deleteById(AppointmentID.unique());

        assertTrue(appointments.findById(appointment.getId()).isEmpty());
    }
}
