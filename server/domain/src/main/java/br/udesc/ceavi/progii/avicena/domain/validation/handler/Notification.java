package br.udesc.ceavi.progii.avicena.domain.validation.handler;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import java.util.ArrayList;
import java.util.List;

public final class Notification implements ValidationHandler {

    private final List<Error> errors = new ArrayList<>();

    private Notification() {}

    public static Notification create() {
        return new Notification();
    }

    @Override
    public Notification append(Error error) {
        errors.add(error);
        return this;
    }

    @Override
    public List<Error> getErrors() {
        return List.copyOf(errors);
    }

    public void throwIfError(String message) {
        if (hasError()) throw new NotificationException(message, this);
    }
}
