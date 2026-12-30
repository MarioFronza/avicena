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
    private final Patient patient =
            PatientPostgresGateway.using(TestDatabase.dsl()).create(Fixtures.patient());
    private final Doctor doctor =
            DoctorPostgresGateway.using(TestDatabase.dsl()).create(Fixtures.doctor());
    private final Nurse nurse = NursePostgresGateway.using(TestDatabase.dsl()).create(Fixtures.nurse());

    @Test
    void createKeepsTheScheduleAndAttendees() {
        Appointment appointment = Appointment.newAppointment(
                new Schedule(Fixtures.MORNING, patient.id(), doctor.id(), nurse.id(), UrgencyStatus.EMERGENCY, "Pain"));

        appointments.create(appointment);

        assertEquals(
                appointment.schedule(),
                appointments.findById(appointment.id()).orElseThrow().schedule());
    }

    @Test
    void updateReschedulesAndChangesAttendees() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));
        Schedule schedule =
                new Schedule(Fixtures.MORNING.plusDays(2), patient.id(), null, nurse.id(), UrgencyStatus.URGENT, null);

        appointments.update(new Appointment(appointment.id(), schedule));

        assertEquals(
                schedule, appointments.findById(appointment.id()).orElseThrow().schedule());
    }

    @Test
    void updateFailsForAMissingAppointment() {
        assertThrows(
                NotFoundException.class, () -> appointments.update(Fixtures.appointment(patient.id(), doctor.id())));
    }

    @Test
    void findByDateAndPatientOrderByTime() {
        Appointment late = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusHours(5), patient.id(), doctor.id(), null, UrgencyStatus.URGENT, null)));
        Appointment early = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));
        Appointment tomorrow = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusDays(1), patient.id(), doctor.id(), null, UrgencyStatus.URGENT, null)));

        assertEquals(List.of(early, late), appointments.findByDate(Fixtures.MORNING.toLocalDate()));
        assertEquals(List.of(early, late, tomorrow), appointments.findByPatient(patient.id()));
        assertEquals(List.of(), appointments.findByPatient(PatientID.unique()));
    }

    @Test
    void existsByAttendee() {
        appointments.create(Fixtures.appointment(patient.id(), doctor.id()));

        assertTrue(appointments.existsByPatient(patient.id()));
        assertTrue(appointments.existsByDoctor(doctor.id()));
        assertFalse(appointments.existsByNurse(nurse.id()));
        assertFalse(appointments.existsByDoctor(DoctorID.unique()));
        assertFalse(appointments.existsByNurse(NurseID.unique()));
    }

    @Test
    void deleteRemovesTheAppointment() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));

        appointments.deleteById(appointment.id());
        appointments.deleteById(AppointmentID.unique());

        assertTrue(appointments.findById(appointment.id()).isEmpty());
    }
}
