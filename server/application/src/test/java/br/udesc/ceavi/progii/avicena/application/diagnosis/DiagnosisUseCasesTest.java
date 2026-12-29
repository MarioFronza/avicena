package br.udesc.ceavi.progii.avicena.application.diagnosis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.diagnosis.create.CreateDiagnosisCommand;
import br.udesc.ceavi.progii.avicena.application.diagnosis.create.DefaultCreateDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.delete.DefaultDeleteDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get.DefaultGetDiagnosisByAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get.DiagnosisOutput;
import br.udesc.ceavi.progii.avicena.application.diagnosis.update.DefaultUpdateDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.update.UpdateDiagnosisCommand;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryAppointmentGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryDiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DiagnosisUseCasesTest {

    private final InMemoryAppointmentGateway appointments = new InMemoryAppointmentGateway();
    private final InMemoryDiagnosisGateway diagnoses = new InMemoryDiagnosisGateway();
    private final Appointment appointment =
            appointments.create(Fixtures.appointment(PatientID.unique(), DoctorID.unique()));
    private final DefaultCreateDiagnosisUseCase create = new DefaultCreateDiagnosisUseCase(diagnoses, appointments);

    @Test
    void createRecordsTheDiagnosisOfAnAppointment() {
        var output = create.execute(command(appointment.getId()));

        assertEquals(
                appointment.getId(),
                diagnoses.findById(output.id()).orElseThrow().getAppointmentId());
    }

    @Test
    void createAllowsOneDiagnosisPerAppointment() {
        create.execute(command(appointment.getId()));

        DomainException exception =
                assertThrows(DomainException.class, () -> create.execute(command(appointment.getId())));

        assertEquals("The appointment already has a diagnosis", exception.getMessage());
    }

    @Test
    void createFailsForAMissingAppointment() {
        assertThrows(NotFoundException.class, () -> create.execute(command(AppointmentID.unique())));
    }

    @Test
    void createRejectsNegativeVitalSigns() {
        var command = new CreateDiagnosisCommand(
                appointment.getId(), new VitalSigns(null, null, -1, null), null, Fixtures.conclusion());

        assertThrows(NotificationException.class, () -> create.execute(command));
    }

    @Test
    void updateReplacesTheClinicalData() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));
        Conclusion conclusion = new Conclusion("Cold", "Tea", null, null);
        VitalSigns vitalSigns = new VitalSigns(BigDecimal.ONE, BigDecimal.TEN, 180, 80);

        new DefaultUpdateDiagnosisUseCase(diagnoses)
                .execute(new UpdateDiagnosisCommand(diagnosis.getId(), vitalSigns, "Better", conclusion));

        Diagnosis stored = diagnoses.findById(diagnosis.getId()).orElseThrow();
        assertEquals(conclusion, stored.getConclusion());
        assertEquals(vitalSigns, stored.getVitalSigns());
        assertEquals("Better", stored.getNotes());
    }

    @Test
    void getFindsTheDiagnosisOfAnAppointment() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));
        var useCase = new DefaultGetDiagnosisByAppointmentUseCase(diagnoses);

        assertEquals(Optional.of(DiagnosisOutput.from(diagnosis)), useCase.execute(appointment.getId()));
        assertEquals(Optional.empty(), useCase.execute(AppointmentID.unique()));
    }

    @Test
    void deleteRemovesTheDiagnosis() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));

        new DefaultDeleteDiagnosisUseCase(diagnoses).execute(diagnosis.getId());

        assertTrue(diagnoses.findById(diagnosis.getId()).isEmpty());
    }

    private static CreateDiagnosisCommand command(AppointmentID appointmentId) {
        return new CreateDiagnosisCommand(appointmentId, Fixtures.vitalSigns(), "Mild fever", Fixtures.conclusion());
    }
}
