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
    private final Patient patient = new PatientPostgresGateway(dsl).create(Fixtures.patient());
    private final Appointment appointment = new AppointmentPostgresGateway(dsl)
            .create(Fixtures.appointment(
                    patient.getId(),
                    new DoctorPostgresGateway(dsl).create(Fixtures.doctor()).getId()));

    @Test
    void createKeepsVitalSignsNotesAndConclusion() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));

        assertSame(diagnosis, diagnoses.findByAppointment(appointment.getId()).orElseThrow());
        assertSame(diagnosis, diagnoses.findById(diagnosis.getId()).orElseThrow());
    }

    @Test
    void emptyVitalSignsStayEmpty() {
        Diagnosis diagnosis = diagnoses.create(Diagnosis.newDiagnosis(
                appointment.getId(),
                new VitalSigns(null, null, null, null),
                null,
                new Conclusion(null, null, null, null)));

        assertSame(diagnosis, diagnoses.findById(diagnosis.getId()).orElseThrow());
    }

    @Test
    void updateReplacesEveryField() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));
        Diagnosis changed = Diagnosis.with(
                diagnosis.getId(),
                appointment.getId(),
                new VitalSigns(new BigDecimal("13.5"), new BigDecimal("38.2"), 160, 55),
                "Worse",
                new Conclusion("Dengue", "Rest", "NS1", "Hydrate"));

        diagnoses.update(changed);

        assertSame(changed, diagnoses.findById(diagnosis.getId()).orElseThrow());
    }

    @Test
    void updateFailsForAMissingDiagnosis() {
        assertThrows(NotFoundException.class, () -> diagnoses.update(Fixtures.diagnosis(appointment)));
    }

    @Test
    void deleteRemovesTheFinalDiagnosisToo() {
        Diagnosis diagnosis = diagnoses.create(Fixtures.diagnosis(appointment));

        diagnoses.deleteById(diagnosis.getId());

        assertTrue(diagnoses.findById(diagnosis.getId()).isEmpty());
        assertEquals(0, dsl.fetchCount(dsl.selectFrom("final_diagnoses")));
    }

    private static void assertSame(Diagnosis expected, Diagnosis actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getAppointmentId(), actual.getAppointmentId());
        assertEquals(expected.getVitalSigns(), actual.getVitalSigns());
        assertEquals(expected.getNotes(), actual.getNotes());
        assertEquals(expected.getConclusion(), actual.getConclusion());
    }
}
