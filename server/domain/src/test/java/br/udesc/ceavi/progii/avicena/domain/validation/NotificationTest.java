package br.udesc.ceavi.progii.avicena.domain.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.ThrowsValidationHandler;
import java.util.List;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void throwIfErrorCarriesEveryCollectedError() {
        Notification notification = Notification.create()
                .append(new Error("name", "must not be blank"))
                .append(new Error("cpf", "must be a valid CPF"));

        NotificationException exception =
                assertThrows(NotificationException.class, () -> notification.throwIfError("Invalid patient"));

        assertEquals("Invalid patient", exception.getMessage());
        assertEquals(notification.getErrors(), exception.getErrors());
    }

    @Test
    void throwIfErrorPassesWhenNothingWasCollected() {
        assertDoesNotThrow(() -> Notification.create().throwIfError("Invalid patient"));
    }

    @Test
    void throwsHandlerFailsOnTheFirstError() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> new ThrowsValidationHandler().append(new Error("name", "must not be blank")));

        assertEquals("name must not be blank", exception.getMessage());
        assertEquals(List.of(new Error("name", "must not be blank")), exception.getErrors());
    }
}
