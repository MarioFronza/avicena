package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class PersonValidator extends Validator {

    private static final int MAX_LENGTH = 255;

    private final Person person;

    public PersonValidator(Person person, ValidationHandler handler) {
        super(handler);
        this.person = person;
    }

    @Override
    public void validate() {
        notBlank("name", person.name(), MAX_LENGTH);
        if (person.cpf() == null || !person.cpf().isValid()) error("cpf", "must be a valid CPF");
        notBlank("phone", person.phone(), MAX_LENGTH);
        notNull("maritalStatus", person.maritalStatus());
        Address address = person.address();
        if (address == null) return;
        notBlank("street", address.street(), MAX_LENGTH);
        notNegative("number", address.number());
        atMost("complement", address.complement(), MAX_LENGTH);
        atMost("neighborhood", address.neighborhood(), MAX_LENGTH);
        notBlank("city", address.city(), MAX_LENGTH);
        atMost("zipCode", address.zipCode(), MAX_LENGTH);
    }
}
