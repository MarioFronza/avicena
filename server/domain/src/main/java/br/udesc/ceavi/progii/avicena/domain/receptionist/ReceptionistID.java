package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record ReceptionistID(UUID value) implements Identifier {

    public static ReceptionistID unique() {
        return new ReceptionistID(UUID.randomUUID());
    }

    public static ReceptionistID from(String value) {
        return new ReceptionistID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
