package br.udesc.ceavi.progii.avicena.infrastructure.diagnosis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.infrastructure.appointment.AppointmentPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.DoctorPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import java.math.BigDecimal;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;

@IntegrationTest
class DiagnosisPostgresGatewayTest {

    private final DSLContext dsl = TestDatabase.dsl();
    private final DiagnosisPostgresGateway diagnoses = new DiagnosisPostgresGateway(dsl);
    private final Patient patient = PatientPostgresGateway.using(dsl).create(Fixtures.patient());
    private final Appointment appointment = new AppointmentPostgresGateway(dsl)
            .create(Fixtures.appointment(
                    patient.id(),
                    DoctorPostgresGateway.using(dsl).create(Fixtures.doctor()).id()));

    @Test
    void createKeepsVitalSignsNotesAndConclusion() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));

        assertEquals(diagnosis, diagnoses.findByAppointment(appointment.id()).orElseThrow());
        assertEquals(diagnosis, diagnoses.findById(diagnosis.id()).orElseThrow());
    }

    @Test
    void emptyVitalSignsStayEmpty() {
        Diagnosis diagnosis = diagnoses.create(Diagnosis.newDiagnosis(
                appointment.id(),
                new VitalSigns(null, null, null, null),
                null,
                new Conclusion(null, null, null, null)));

        assertEquals(diagnosis, diagnoses.findById(diagnosis.id()).orElseThrow());
    }

    @Test
    void updateReplacesEveryField() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));
        Diagnosis changed = new Diagnosis(
                diagnosis.id(),
                appointment.id(),
                new VitalSigns(new BigDecimal("13.5"), new BigDecimal("38.2"), 160, 55),
                "Worse",
                new Conclusion("Dengue", "Rest", "NS1", "Hydrate"));

        diagnoses.update(changed);

        assertEquals(changed, diagnoses.findById(diagnosis.id()).orElseThrow());
    }

    @Test
    void updateFailsForAMissingDiagnosis() {
        assertThrows(NotFoundException.class, () -> diagnoses.update(Fixtures.diagnosis(appointment)));
    }

    @Test
    void deleteRemovesTheFinalDiagnosisToo() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));

        diagnoses.deleteById(diagnosis.id());

        assertTrue(diagnoses.findById(diagnosis.id()).isEmpty());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("final_diagnoses")));
    }
}
