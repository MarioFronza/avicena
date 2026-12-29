package br.udesc.ceavi.progii.avicena.application.diagnosis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.DefaultGeneratePrescriptionUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.GeneratePrescriptionCommand;
import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.GeneratePrescriptionOutput;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryAppointmentGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryDiagnosisGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryPeopleGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryUserGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Prescription;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeneratePrescriptionUseCaseTest {

    private final InMemoryUserGateway users = new InMemoryUserGateway();
    private final InMemoryAppointmentGateway appointments = new InMemoryAppointmentGateway();
    private final InMemoryDiagnosisGateway diagnoses = new InMemoryDiagnosisGateway();
    private final InMemoryPeopleGateway<Patient, PatientID> patients = new InMemoryPeopleGateway<>();
    private final InMemoryPeopleGateway<Doctor, DoctorID> doctors = new InMemoryPeopleGateway<>();
    private final List<Prescription> printed = new ArrayList<>();
    private final Clock clock = Clock.fixed(Fixtures.MORNING.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final DefaultGeneratePrescriptionUseCase useCase = new DefaultGeneratePrescriptionUseCase(
            users, appointments, diagnoses, patients, doctors, this::print, clock);

    private final Patient patient = patients.create(Fixtures.patient());
    private final Doctor doctor = doctors.create(Fixtures.doctor());
    private final User physician = users.create(Fixtures.user(Role.DOCTOR));
    private final Appointment appointment = appointments.create(Fixtures.appointment(patient.id(), doctor.id()));

    @Test
    void aDoctorPrintsThePrescriptionOfTheDiagnosis() {
        diagnoses.create(Fixtures.diagnosis(appointment));

        GeneratePrescriptionOutput output =
                useCase.execute(new GeneratePrescriptionCommand(appointment.id(), physician.id()));

        Prescription prescription = printed.getFirst();
        assertEquals(LocalDate.of(2026, 8, 5), prescription.issuedOn());
        assertEquals("Ana Patient", prescription.patientName());
        assertEquals(doctor.crm(), prescription.doctorCrm());
        assertEquals("Paracetamol 500mg", prescription.medications());
        assertEquals("prescription-" + appointment.id() + ".pdf", output.fileName());
        assertEquals("Ana Patient", new String(output.document(), StandardCharsets.UTF_8));
    }

    @Test
    void onlyADoctorGeneratesAPrescription() {
        diagnoses.create(Fixtures.diagnosis(appointment));
        User nurse = users.create(Fixtures.user(Role.NURSE, Role.ADMIN));

        assertRefused(
                "Only a doctor can generate a prescription",
                new GeneratePrescriptionCommand(appointment.id(), nurse.id()));
    }

    @Test
    void aPrescriptionNeedsADiagnosisWithMedication() {
        assertRefused(
                "The appointment has no diagnosis yet",
                new GeneratePrescriptionCommand(appointment.id(), physician.id()));

        diagnoses.create(Diagnosis.newDiagnosis(
                appointment.id(), Fixtures.vitalSigns(), null, new Conclusion("Flu", "", null, null)));

        assertRefused(
                "The diagnosis prescribes no medication",
                new GeneratePrescriptionCommand(appointment.id(), physician.id()));
    }

    @Test
    void aPrescriptionNeedsTheDoctorOfTheAppointment() {
        Appointment withNurse = appointments.create(Appointment.newAppointment(
                new Schedule(Fixtures.MORNING, patient.id(), null, NurseID.unique(), UrgencyStatus.URGENT, null)));
        diagnoses.create(Fixtures.diagnosis(withNurse));

        assertRefused(
                "A prescription needs the doctor of the appointment",
                new GeneratePrescriptionCommand(withNurse.id(), physician.id()));
    }

    private void assertRefused(String message, GeneratePrescriptionCommand command) {
        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(command));
        assertEquals(message, exception.getMessage());
    }

    private byte[] print(Prescription prescription) {
        printed.add(prescription);
        return prescription.patientName().getBytes(StandardCharsets.UTF_8);
    }
}
