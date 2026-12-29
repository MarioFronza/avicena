package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public final class FieldErrors {

    private FieldErrors() {}

    public static Map<String, String> of(ApiException exception) {
        return exception.errors().stream()
                .collect(Collectors.toMap(
                        FieldError::field, FieldError::message, (first, second) -> first, LinkedHashMap::new));
    }

    public static String describe(ApiException exception) {
        return exception.getMessage()
                + exception.errors().stream()
                        .map(error -> "\n• " + Labels.of(error.field()) + " " + error.message())
                        .collect(Collectors.joining());
    }
}
