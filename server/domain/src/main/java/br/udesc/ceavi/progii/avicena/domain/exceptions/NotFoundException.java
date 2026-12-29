package br.udesc.ceavi.progii.avicena.domain.exceptions;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import java.util.List;

public class NotFoundException extends DomainException {

    private NotFoundException(String message) {
        super(message, List.of());
    }

    public static NotFoundException with(Class<? extends AggregateRoot<?>> aggregate, Identifier id) {
        return new NotFoundException(aggregate.getSimpleName() + " with ID " + id.value() + " was not found");
    }
}
