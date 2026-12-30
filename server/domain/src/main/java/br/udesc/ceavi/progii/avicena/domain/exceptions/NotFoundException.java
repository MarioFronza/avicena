package br.udesc.ceavi.progii.avicena.domain.exceptions;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.List;

public final class NotFoundException extends DomainException {

    private NotFoundException(String message) {
        super(message, List.of());
    }

    public static NotFoundException with(Class<?> aggregate, Identifier id) {
        return new NotFoundException(aggregate.getSimpleName() + " with ID " + id.value() + " was not found");
    }
}
