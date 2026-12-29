package br.udesc.ceavi.progii.avicena.domain.user;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.UUID;

public record UserID(UUID value) implements Identifier {

    public static UserID unique() {
        return new UserID(UUID.randomUUID());
    }

    public static UserID from(String value) {
        return new UserID(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
