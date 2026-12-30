package br.udesc.ceavi.progii.avicena.application.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.appointment.create.CreateAppointmentCommand;
import br.udesc.ceavi.progii.avicena.application.appointment.create.DefaultCreateAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.delete.DefaultDeleteAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get.AppointmentOutput;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get.DefaultGetAppointmentByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.AppointmentListOutput;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.DefaultListAppointmentsUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.ListAppointmentsCommand;
import br.udesc.ceavi.progii.avicena.application.appointment.update.DefaultUpdateAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.update.UpdateAppointmentCommand;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryAppointmentGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryDiagnosisGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryPeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class AppointmentUseCasesTest {

    private final InMemoryAppointmentGateway appointments = new InMemoryAppointmentGateway();
    private final InMemoryDiagnosisGateway diagnoses = new InMemoryDiagnosisGateway();
    private final InMemoryPeopleGateway<Patient, PatientID> patients = new InMemoryPeopleGateway<>();
    private final InMemoryPeopleGateway<Doctor, DoctorID> doctors = new InMemoryPeopleGateway<>();
    private final InMemoryPeopleGateway<Nurse, NurseID> nurses = new InMemoryPeopleGateway<>();
    private final Attendance attendance = new Attendance(patients, doctors, nurses);
    private final Patient patient = patients.create(Fixtures.patient());
    private final Doctor doctor = doctors.create(Fixtures.doctor());
    private final Nurse nurse = nurses.create(Fixtures.nurse());

    @Test
    void createSchedulesAnAppointmentWithKnownAttendees() {
        var useCase = new DefaultCreateAppointmentUseCase(appointments, attendance);
        Schedule schedule = Fixtures.schedule(patient.id(), doctor.id());

        var output = useCase.execute(new CreateAppointmentCommand(schedule));

        assertEquals(schedule, appointments.findById(output.id()).orElseThrow().schedule());
    }

    @Test
    void createRejectsAttendeesThatDoNotExist() {
        var useCase = new DefaultCreateAppointmentUseCase(appointments, attendance);
        Schedule schedule = new Schedule(
                Fixtures.MORNING, PatientID.unique(), DoctorID.unique(), NurseID.unique(), UrgencyStatus.URGENT, null);

        NotificationException exception = assertThrows(
                NotificationException.class, () -> useCase.execute(new CreateAppointmentCommand(schedule)));

        assertEquals(
                List.of(
                        new Error("patient", "was not found"),
                        new Error("doctor", "was not found"),
                        new Error("nurse", "was not found")),
                exception.getErrors());
    }

    @Test
    void updateReschedulesTheAppointment() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));
        var useCase = new DefaultUpdateAppointmentUseCase(appointments, attendance);
        Schedule schedule = new Schedule(
                Fixtures.MORNING.plusDays(1), patient.id(), null, nurse.id(), UrgencyStatus.EMERGENCY, "Cough");

        useCase.execute(new UpdateAppointmentCommand(appointment.id(), schedule));

        assertEquals(
                schedule, appointments.findById(appointment.id()).orElseThrow().schedule());
    }

    @Test
    void deleteRefusesAnAppointmentWithADiagnosis() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));
        diagnoses.create(Fixtures.diagnosis(appointment));
        var useCase = new DefaultDeleteAppointmentUseCase(appointments, diagnoses);

        assertThrows(DomainException.class, () -> useCase.execute(appointment.id()));
        assertTrue(appointments.findById(appointment.id()).isPresent());
    }

    @Test
    void deleteRemovesAnAppointmentWithoutDiagnosis() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));

        new DefaultDeleteAppointmentUseCase(appointments, diagnoses).execute(appointment.id());

        assertTrue(appointments.findById(appointment.id()).isEmpty());
    }

    @Test
    void getNamesThePeopleInvolved() {
        Appointment appointment = appointments.create(Appointment.newAppointment(
                new Schedule(Fixtures.MORNING, patient.id(), doctor.id(), nurse.id(), UrgencyStatus.URGENT, null)));

        AppointmentOutput output =
                new DefaultGetAppointmentByIdUseCase(appointments, attendance).execute(appointment.id());

        assertEquals("Ana Patient", output.patientName());
        assertEquals("Bruno Doctor", output.doctorName());
        assertEquals("Carla Nurse", output.nurseName());
    }

    @Test
    void listReturnsTheAppointmentsOfADayInTimeOrder() {
        Appointment late = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusHours(3), patient.id(), doctor.id(), null, UrgencyStatus.URGENT, null)));
        Appointment early = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));
        appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusDays(1), patient.id(), doctor.id(), null, UrgencyStatus.URGENT, null)));
        var useCase = new DefaultListAppointmentsUseCase(appointments, attendance);

        List<AppointmentListOutput> day = useCase.execute(ListAppointmentsCommand.on(Fixtures.MORNING.toLocalDate()));

        assertEquals(
                List.of(early.id(), late.id()),
                day.stream().map(AppointmentListOutput::id).toList());
        assertEquals("Bruno Doctor", day.getFirst().doctorName());
    }

    @Test
    void listReturnsTheHistoryOfAPatient() {
        Patient other = patients.create(Fixtures.patient());
        Appointment mine = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));
        appointments.create(Fixtures.appointment(other.id(), doctor.id()));
        var useCase = new DefaultListAppointmentsUseCase(appointments, attendance);

        List<AppointmentListOutput> history = useCase.execute(ListAppointmentsCommand.of(patient.id()));

        assertEquals(
                List.of(mine.id()),
                history.stream().map(AppointmentListOutput::id).toList());
    }
}
