package br.udesc.ceavi.progii.avicena.domain.doctor;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record DoctorID(UUID value) implements Identifier {

    public static DoctorID unique() {
        return new DoctorID(UUID.randomUUID());
    }

    public static DoctorID from(String value) {
        return new DoctorID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
