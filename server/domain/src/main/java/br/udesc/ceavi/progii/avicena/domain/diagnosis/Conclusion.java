package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Conclusion(String disease, String medications, String examNotes, String description)
        implements ValueObject {

    private static final int MAX_LENGTH = 255;

    public boolean prescribesMedication() {
        return medications != null && !medications.isBlank();
    }

    void validate(Validator validator) {
        validator
                .atMost("disease", disease, MAX_LENGTH)
                .atMost("medications", medications, MAX_LENGTH)
                .atMost("examNotes", examNotes, MAX_LENGTH)
                .atMost("description", description, MAX_LENGTH);
    }
}
