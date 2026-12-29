package br.udesc.ceavi.progii.avicena.domain;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import java.util.Objects;

public abstract class Entity<ID extends Identifier> {

    protected final ID id;

    protected Entity(ID id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public ID getId() {
        return id;
    }

    public abstract void validate(ValidationHandler handler);

    @Override
    public final boolean equals(Object other) {
        return other != null && other.getClass() == getClass() && ((Entity<?>) other).id.equals(id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
