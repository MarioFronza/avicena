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
import br.udesc.ceavi.progii.avicena.application.support.InMemoryDoctorGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryNurseGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryPatientGateway;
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
    private final InMemoryPatientGateway patients = new InMemoryPatientGateway();
    private final InMemoryDoctorGateway doctors = new InMemoryDoctorGateway();
    private final InMemoryNurseGateway nurses = new InMemoryNurseGateway();
    private final Patient patient = patients.create(Fixtures.patient());
    private final Doctor doctor = doctors.create(Fixtures.doctor());
    private final Nurse nurse = nurses.create(Fixtures.nurse());

    @Test
    void createSchedulesAnAppointmentWithKnownAttendees() {
        var useCase = new DefaultCreateAppointmentUseCase(appointments, patients, doctors, nurses);
        Schedule schedule = Fixtures.schedule(patient.getId(), doctor.getId());

        var output = useCase.execute(new CreateAppointmentCommand(schedule));

        assertEquals(schedule, appointments.findById(output.id()).orElseThrow().getSchedule());
    }

    @Test
    void createRejectsAttendeesThatDoNotExist() {
        var useCase = new DefaultCreateAppointmentUseCase(appointments, patients, doctors, nurses);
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
        Appointment appointment = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));
        var useCase = new DefaultUpdateAppointmentUseCase(appointments, patients, doctors, nurses);
        Schedule schedule = new Schedule(
                Fixtures.MORNING.plusDays(1), patient.getId(), null, nurse.getId(), UrgencyStatus.EMERGENCY, "Cough");

        useCase.execute(new UpdateAppointmentCommand(appointment.getId(), schedule));

        assertEquals(
                schedule,
                appointments.findById(appointment.getId()).orElseThrow().getSchedule());
    }

    @Test
    void deleteRefusesAnAppointmentWithADiagnosis() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));
        diagnoses.create(Fixtures.diagnosis(appointment));
        var useCase = new DefaultDeleteAppointmentUseCase(appointments, diagnoses);

        assertThrows(DomainException.class, () -> useCase.execute(appointment.getId()));
        assertTrue(appointments.findById(appointment.getId()).isPresent());
    }

    @Test
    void deleteRemovesAnAppointmentWithoutDiagnosis() {
        Appointment appointment = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));

        new DefaultDeleteAppointmentUseCase(appointments, diagnoses).execute(appointment.getId());

        assertTrue(appointments.findById(appointment.getId()).isEmpty());
    }

    @Test
    void getNamesThePeopleInvolved() {
        Appointment appointment = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING, patient.getId(), doctor.getId(), nurse.getId(), UrgencyStatus.URGENT, null)));

        AppointmentOutput output = new DefaultGetAppointmentByIdUseCase(appointments, patients, doctors, nurses)
                .execute(appointment.getId());

        assertEquals("Ana Patient", output.patientName());
        assertEquals("Bruno Doctor", output.doctorName());
        assertEquals("Carla Nurse", output.nurseName());
    }

    @Test
    void listReturnsTheAppointmentsOfADayInTimeOrder() {
        Appointment late = appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusHours(3), patient.getId(), doctor.getId(), null, UrgencyStatus.URGENT, null)));
        Appointment early = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));
        appointments.create(Appointment.newAppointment(new Schedule(
                Fixtures.MORNING.plusDays(1), patient.getId(), doctor.getId(), null, UrgencyStatus.URGENT, null)));
        var useCase = new DefaultListAppointmentsUseCase(appointments, patients, doctors, nurses);

        List<AppointmentListOutput> day = useCase.execute(ListAppointmentsCommand.on(Fixtures.MORNING.toLocalDate()));

        assertEquals(
                List.of(early.getId(), late.getId()),
                day.stream().map(AppointmentListOutput::id).toList());
        assertEquals("Bruno Doctor", day.getFirst().doctorName());
    }

    @Test
    void listReturnsTheHistoryOfAPatient() {
        Patient other = patients.create(Fixtures.patient());
        Appointment mine = appointments.create(Fixtures.appointment(patient.getId(), doctor.getId()));
        appointments.create(Fixtures.appointment(other.getId(), doctor.getId()));
        var useCase = new DefaultListAppointmentsUseCase(appointments, patients, doctors, nurses);

        List<AppointmentListOutput> history = useCase.execute(ListAppointmentsCommand.of(patient.getId()));

        assertEquals(
                List.of(mine.getId()),
                history.stream().map(AppointmentListOutput::id).toList());
    }
}
