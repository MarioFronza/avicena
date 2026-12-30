package br.udesc.ceavi.progii.avicena.infrastructure.persistence;

import java.util.HashMap;
import java.util.Map;
import org.jooq.Field;

public final class Columns {

    private final Map<Field<?>, Object> values = new HashMap<>();

    private Columns() {}

    public static <T> Columns with(Field<T> field, T value) {
        return new Columns().and(field, value);
    }

    public static <T> Columns with(Field<T> field, Field<T> value) {
        return new Columns().and(field, value);
    }

    public <T> Columns and(Field<T> field, T value) {
        values.put(field, value);
        return this;
    }

    public <T> Columns and(Field<T> field, Field<T> value) {
        values.put(field, value);
        return this;
    }

    public Map<Field<?>, Object> map() {
        return values;
    }
}
