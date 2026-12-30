package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record AppointmentID(UUID value) implements Identifier {

    public static AppointmentID unique() {
        return new AppointmentID(UUID.randomUUID());
    }

    public static AppointmentID from(String value) {
        return new AppointmentID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
