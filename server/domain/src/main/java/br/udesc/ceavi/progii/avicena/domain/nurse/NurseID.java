package br.udesc.ceavi.progii.avicena.domain.nurse;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record NurseID(UUID value) implements Identifier {

    public static NurseID unique() {
        return new NurseID(UUID.randomUUID());
    }

    public static NurseID from(String value) {
        return new NurseID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
