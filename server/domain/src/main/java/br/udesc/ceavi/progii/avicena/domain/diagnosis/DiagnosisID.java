package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record DiagnosisID(UUID value) implements Identifier {

    public static DiagnosisID unique() {
        return new DiagnosisID(UUID.randomUUID());
    }

    public static DiagnosisID from(String value) {
        return new DiagnosisID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
