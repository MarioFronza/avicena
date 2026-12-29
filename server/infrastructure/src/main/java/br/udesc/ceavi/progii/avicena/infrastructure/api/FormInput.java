package br.udesc.ceavi.progii.avicena.infrastructure.api;

import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.math.BigDecimal;
import java.util.function.Function;

public final class FormInput {

    private final Notification notification = Notification.create();

    public Integer integer(String field, String raw) {
        if (blank(raw)) return null;
        try {
            return Integer.valueOf(raw.strip());
        } catch (NumberFormatException e) {
            notification.append(new Error(field, "must be a whole number"));
            return null;
        }
    }

    public BigDecimal decimal(String field, String raw) {
        if (blank(raw)) return null;
        try {
            return new BigDecimal(raw.strip().replace(',', '.'));
        } catch (NumberFormatException e) {
            notification.append(new Error(field, "must be a number"));
            return null;
        }
    }

    public <T> T reference(String field, String raw, Function<String, T> parse) {
        if (blank(raw)) return null;
        try {
            return parse.apply(raw.strip());
        } catch (IllegalArgumentException e) {
            notification.append(new Error(field, "is not a valid reference"));
            return null;
        }
    }

    public void throwIfError(String message) {
        notification.throwIfError(message);
    }

    public static String text(String raw) {
        return blank(raw) ? null : raw.strip();
    }

    private static boolean blank(String raw) {
        return raw == null || raw.isBlank();
    }
}
