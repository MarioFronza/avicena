package br.udesc.ceavi.progii.avicena.domain.patient;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record PatientID(UUID value) implements Identifier {

    public static PatientID unique() {
        return new PatientID(UUID.randomUUID());
    }

    public static PatientID from(String value) {
        return new PatientID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
