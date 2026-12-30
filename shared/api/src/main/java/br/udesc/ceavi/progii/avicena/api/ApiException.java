package br.udesc.ceavi.progii.avicena.api;

import java.util.List;

public final class ApiException extends RuntimeException {

    public enum Kind {
        INVALID,
        NOT_FOUND,
        REJECTED,
        UNEXPECTED
    }

    private final Kind kind;
    private final List<FieldError> errors;

    public ApiException(Kind kind, String message, List<FieldError> errors) {
        super(message);
        this.kind = kind;
        this.errors = List.copyOf(errors);
    }

    public Kind kind() {
        return kind;
    }

    public List<FieldError> errors() {
        return errors;
    }
}
