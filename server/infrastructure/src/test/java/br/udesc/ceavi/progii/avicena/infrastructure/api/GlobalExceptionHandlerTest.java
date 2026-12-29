package br.udesc.ceavi.progii.avicena.infrastructure.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.util.List;
import org.junit.jupiter.api.Test;

class GlobalExceptionHandlerTest {

    @Test
    void anInvalidCommandKeepsItsFieldErrors() {
        ApiException exception = assertThrows(
                ApiException.class,
                () -> GlobalExceptionHandler.handle(() -> {
                    throw new NotificationException(
                            "Could not create the patient",
                            Notification.create().append(new Error("cpf", "is invalid")));
                }));

        assertEquals(ApiException.Kind.INVALID, exception.kind());
        assertEquals(List.of(new FieldError("cpf", "is invalid")), exception.errors());
    }

    @Test
    void anUnexpectedFailureHidesItsDetails() {
        ApiException exception = assertThrows(
                ApiException.class,
                () -> GlobalExceptionHandler.handle(() -> {
                    throw new IllegalStateException("password authentication failed for user avicena");
                }));

        assertEquals(ApiException.Kind.UNEXPECTED, exception.kind());
        assertEquals("Something went wrong. Please try again.", exception.getMessage());
    }
}
