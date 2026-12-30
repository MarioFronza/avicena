package br.udesc.ceavi.progii.avicena.domain.validation;

import java.math.BigDecimal;

public final class Validator {

    private final ValidationHandler handler;

    private Validator(ValidationHandler handler) {
        this.handler = handler;
    }

    public static Validator on(ValidationHandler handler) {
        return new Validator(handler);
    }

    public Validator check(boolean valid, String field, String message) {
        if (!valid) handler.append(new Error(field, message));
        return this;
    }

    public Validator notNull(String field, Object value) {
        return check(value != null, field, "must not be empty");
    }

    public Validator notBlank(String field, String value, int maxLength) {
        return value == null || value.isBlank()
                ? check(false, field, "must not be blank")
                : atMost(field, value, maxLength);
    }

    public Validator atMost(String field, String value, int maxLength) {
        return check(
                value == null || value.length() <= maxLength, field, "must have at most " + maxLength + " characters");
    }

    public Validator atMost(String field, BigDecimal value, BigDecimal max) {
        return check(value == null || value.compareTo(max) <= 0, field, "must be at most " + max);
    }

    public Validator notNegative(String field, Number value) {
        return check(value == null || new BigDecimal(value.toString()).signum() >= 0, field, "must not be negative");
    }

    public Validator present(String field, Number value) {
        return notNull(field, value).notNegative(field, value);
    }
}
