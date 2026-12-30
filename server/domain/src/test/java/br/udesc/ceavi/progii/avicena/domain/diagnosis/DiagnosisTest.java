package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import static br.udesc.ceavi.progii.avicena.domain.Fixtures.errorsOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class DiagnosisTest {

    @Test
    void newDiagnosisIsValid() {
        assertEquals(
                List.of(), errorsOf(Fixtures.diagnosis(Fixtures.appointment(PatientID.unique(), DoctorID.unique()))));
    }

    @Test
    void everyVitalSignIsOptional() {
        Diagnosis diagnosis = Diagnosis.newDiagnosis(
                AppointmentID.unique(),
                new VitalSigns(null, null, null, null),
                null,
                new Conclusion(null, null, null, null));

        assertEquals(List.of(), errorsOf(diagnosis));
    }

    @Test
    void validateRejectsNegativeVitalSigns() {
        Diagnosis diagnosis = Diagnosis.newDiagnosis(
                AppointmentID.unique(),
                new VitalSigns(new BigDecimal("-1"), new BigDecimal("-1"), -1, -1),
                null,
                Fixtures.conclusion());

        assertEquals(
                List.of(
                        "bloodPressure must not be negative",
                        "temperature must not be negative",
                        "height must not be negative",
                        "weight must not be negative"),
                errorsOf(diagnosis));
    }

    @Test
    void validateRejectsATemperatureTheColumnCannotHold() {
        Diagnosis diagnosis = Diagnosis.newDiagnosis(
                AppointmentID.unique(),
                new VitalSigns(null, new BigDecimal("1000"), null, null),
                null,
                Fixtures.conclusion());

        assertEquals(List.of("temperature must be at most 999.9"), errorsOf(diagnosis));
    }

    @Test
    void validateRequiresTheAppointment() {
        Diagnosis diagnosis = Diagnosis.newDiagnosis(null, Fixtures.vitalSigns(), null, Fixtures.conclusion());

        assertEquals(List.of("appointment must not be empty"), errorsOf(diagnosis));
    }

    @Test
    void aConclusionPrescribesMedicationOnlyWhenItNamesOne() {
        assertTrue(Fixtures.conclusion().prescribesMedication());
        assertFalse(new Conclusion("Flu", " ", null, null).prescribesMedication());
    }
}
