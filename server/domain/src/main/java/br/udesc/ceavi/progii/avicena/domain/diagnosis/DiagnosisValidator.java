package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.math.BigDecimal;

public class DiagnosisValidator extends Validator {

    private static final int MAX_LENGTH = 255;
    private static final BigDecimal MAX_TEMPERATURE = new BigDecimal("999.9");

    private final Diagnosis diagnosis;

    public DiagnosisValidator(Diagnosis diagnosis, ValidationHandler handler) {
        super(handler);
        this.diagnosis = diagnosis;
    }

    @Override
    public void validate() {
        notNull("appointment", diagnosis.getAppointmentId());
        VitalSigns vitalSigns = diagnosis.getVitalSigns();
        notNegative("bloodPressure", vitalSigns.bloodPressure());
        notNegative("temperature", vitalSigns.temperature());
        if (vitalSigns.temperature() != null && vitalSigns.temperature().compareTo(MAX_TEMPERATURE) > 0)
            error("temperature", "must be at most " + MAX_TEMPERATURE);
        notNegative("height", vitalSigns.height());
        notNegative("weight", vitalSigns.weight());
        atMost("notes", diagnosis.getNotes(), MAX_LENGTH);
        Conclusion conclusion = diagnosis.getConclusion();
        atMost("disease", conclusion.disease(), MAX_LENGTH);
        atMost("medications", conclusion.medications(), MAX_LENGTH);
        atMost("examNotes", conclusion.examNotes(), MAX_LENGTH);
        atMost("description", conclusion.description(), MAX_LENGTH);
    }
}
