package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Diagnosis(
        DiagnosisID id, AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion)
        implements AggregateRoot<DiagnosisID> {

    private static final int MAX_LENGTH = 255;

    public static Diagnosis newDiagnosis(
            AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion) {
        return new Diagnosis(DiagnosisID.unique(), appointmentId, vitalSigns, notes, conclusion);
    }

    @Override
    public void validate(ValidationHandler handler) {
        Validator validator =
                Validator.on(handler).notNull("appointment", appointmentId).atMost("notes", notes, MAX_LENGTH);
        vitalSigns.validate(validator);
        conclusion.validate(validator);
    }
}
