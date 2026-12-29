package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;

public record Conclusion(String disease, String medications, String examNotes, String description)
        implements ValueObject {

    public boolean prescribesMedication() {
        return medications != null && !medications.isBlank();
    }
}
