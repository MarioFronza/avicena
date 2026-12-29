package br.udesc.ceavi.progii.avicena.infrastructure.api;

import java.util.Objects;
import java.util.Optional;

public final class Values {

    private Values() {}

    public static String text(Object value) {
        return Objects.toString(value, null);
    }

    public static <E extends Enum<E>> E convert(Enum<?> value, Class<E> type) {
        return Optional.ofNullable(value)
                .map(present -> Enum.valueOf(type, present.name()))
                .orElse(null);
    }
}
