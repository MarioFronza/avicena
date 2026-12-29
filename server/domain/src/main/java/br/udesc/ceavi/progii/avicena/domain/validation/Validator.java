package br.udesc.ceavi.progii.avicena.domain.validation;

import java.math.BigDecimal;

public abstract class Validator {

    private final ValidationHandler handler;

    protected Validator(ValidationHandler handler) {
        this.handler = handler;
    }

    public abstract void validate();

    protected void error(String field, String message) {
        handler.append(new Error(field, message));
    }

    protected void notNull(String field, Object value) {
        if (value == null) error(field, "must not be empty");
    }

    protected void notBlank(String field, String value, int maxLength) {
        if (value == null || value.isBlank()) error(field, "must not be blank");
        else atMost(field, value, maxLength);
    }

    protected void atMost(String field, String value, int maxLength) {
        if (value != null && value.length() > maxLength) error(field, "must have at most " + maxLength + " characters");
    }

    protected void notNegative(String field, Number value) {
        if (value != null && new BigDecimal(value.toString()).signum() < 0) error(field, "must not be negative");
    }
}
