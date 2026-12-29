package br.udesc.ceavi.progii.avicena.domain.user;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class UserValidator extends Validator {

    private static final int MAX_LENGTH = 255;

    private final User user;

    public UserValidator(User user, ValidationHandler handler) {
        super(handler);
        this.user = user;
    }

    @Override
    public void validate() {
        notBlank("username", user.getUsername(), MAX_LENGTH);
        if (user.getUsername() != null && user.getUsername().chars().anyMatch(Character::isWhitespace))
            error("username", "must not contain spaces");
        if (user.getRoles().isEmpty()) error("roles", "must have at least one role");
    }
}
