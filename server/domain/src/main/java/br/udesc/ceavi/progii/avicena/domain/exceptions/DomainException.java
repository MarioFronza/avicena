package br.udesc.ceavi.progii.avicena.domain.exceptions;

import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;

public class DomainException extends RuntimeException {

    private final List<Error> errors;

    protected DomainException(String message, List<Error> errors) {
        super(message, null, true, false);
        this.errors = List.copyOf(errors);
    }

    public static DomainException with(Error error) {
        return new DomainException(error.field() + " " + error.message(), List.of(error));
    }

    public static DomainException with(String message) {
        return new DomainException(message, List.of());
    }

    public List<Error> getErrors() {
        return errors;
    }
}
