package br.udesc.ceavi.progii.avicena.infrastructure.api;

import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Function;

public final class FormInput {

    private final Notification notification = Notification.create();

    public Integer integer(String field, String raw) {
        return parse(field, raw, Integer::valueOf, "must be a whole number");
    }

    public BigDecimal decimal(String field, String raw) {
        return parse(field, raw, value -> new BigDecimal(value.replace(',', '.')), "must be a number");
    }

    public <T> T reference(String field, String raw, Function<String, T> parse) {
        return parse(field, raw, parse, "is not a valid reference");
    }

    public void throwIfError(String message) {
        notification.throwIfError(message);
    }

    public static String text(String raw) {
        return Optional.ofNullable(raw)
                .map(String::strip)
                .filter(value -> !value.isEmpty())
                .orElse(null);
    }

    private <T> T parse(String field, String raw, Function<String, T> parse, String message) {
        try {
            return Optional.ofNullable(text(raw)).map(parse).orElse(null);
        } catch (IllegalArgumentException e) {
            notification.append(new Error(field, message));
            return null;
        }
    }
}
