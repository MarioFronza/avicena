package br.udesc.ceavi.progii.avicena.infrastructure.api;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.ApiException.Kind;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import java.util.List;
import java.util.function.Supplier;

public final class GlobalExceptionHandler {

    private static final System.Logger LOG = System.getLogger(GlobalExceptionHandler.class.getName());

    private GlobalExceptionHandler() {}

    public static <T> T handle(Supplier<T> call) {
        try {
            return call.get();
        } catch (NotificationException e) {
            throw problem(Kind.INVALID, e);
        } catch (NotFoundException e) {
            throw problem(Kind.NOT_FOUND, e);
        } catch (DomainException e) {
            throw problem(Kind.REJECTED, e);
        } catch (ApiException e) {
            throw e;
        } catch (RuntimeException e) {
            LOG.log(System.Logger.Level.ERROR, "Unexpected failure", e);
            throw new ApiException(Kind.UNEXPECTED, "Something went wrong. Please try again.", List.of());
        }
    }

    public static void handle(Runnable call) {
        handle(() -> {
            call.run();
            return null;
        });
    }

    private static ApiException problem(Kind kind, DomainException e) {
        List<FieldError> errors = e.getErrors().stream()
                .map(error -> new FieldError(error.field(), error.message()))
                .toList();
        return new ApiException(kind, e.getMessage(), errors);
    }
}
