package br.udesc.ceavi.progii.avicena.domain.user;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class PasswordValidator extends Validator {

    private static final int MIN_LENGTH = 8;

    private final String password;

    public PasswordValidator(String password, ValidationHandler handler) {
        super(handler);
        this.password = password;
    }

    @Override
    public void validate() {
        if (password == null || password.length() < MIN_LENGTH)
            error("password", "must have at least " + MIN_LENGTH + " characters");
    }
}
