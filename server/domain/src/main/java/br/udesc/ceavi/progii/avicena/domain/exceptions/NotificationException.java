package br.udesc.ceavi.progii.avicena.domain.exceptions;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public class NotificationException extends DomainException {

    public NotificationException(String message, ValidationHandler notification) {
        super(message, notification.getErrors());
    }
}
