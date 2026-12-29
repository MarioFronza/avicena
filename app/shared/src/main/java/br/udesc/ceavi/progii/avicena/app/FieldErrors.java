package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FieldErrors {

    private FieldErrors() {}

    public static Map<String, String> of(ApiException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : exception.errors()) errors.putIfAbsent(error.field(), error.message());
        return errors;
    }

    public static String describe(ApiException exception) {
        StringBuilder text = new StringBuilder(exception.getMessage());
        for (FieldError error : exception.errors())
            text.append("\n• ").append(Labels.of(error.field())).append(" ").append(error.message());
        return text.toString();
    }
}
