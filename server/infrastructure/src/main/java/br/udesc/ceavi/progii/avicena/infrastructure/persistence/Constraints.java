package br.udesc.ceavi.progii.avicena.infrastructure.persistence;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.jooq.exception.DataAccessException;
import org.postgresql.util.PSQLException;

public final class Constraints {

    private Constraints() {}

    public static <T> T translating(Map<String, Error> violations, String message, Supplier<T> write) {
        try {
            return write.get();
        } catch (DataAccessException e) {
            Error error = Optional.ofNullable(e.getCause(PSQLException.class))
                    .map(PSQLException::getServerErrorMessage)
                    .map(server -> violations.get(server.getConstraint()))
                    .orElseThrow(() -> e);
            throw new NotificationException(message, Notification.create().append(error));
        }
    }
}
