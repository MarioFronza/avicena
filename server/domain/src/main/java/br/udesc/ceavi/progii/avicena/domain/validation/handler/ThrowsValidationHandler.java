package br.udesc.ceavi.progii.avicena.domain.validation.handler;

import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import java.util.List;

public final class ThrowsValidationHandler implements ValidationHandler {

    @Override
    public ValidationHandler append(Error error) {
        throw DomainException.with(error);
    }

    @Override
    public List<Error> getErrors() {
        return List.of();
    }
}
