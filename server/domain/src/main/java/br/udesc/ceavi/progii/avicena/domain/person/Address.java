package br.udesc.ceavi.progii.avicena.domain.person;

import static br.udesc.ceavi.progii.avicena.domain.person.Person.MAX_LENGTH;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Address(
        String street, Integer number, String complement, String neighborhood, String city, String zipCode)
        implements ValueObject {

    void validate(Validator validator) {
        validator
                .notBlank("street", street, MAX_LENGTH)
                .notNegative("number", number)
                .atMost("complement", complement, MAX_LENGTH)
                .atMost("neighborhood", neighborhood, MAX_LENGTH)
                .notBlank("city", city, MAX_LENGTH)
                .atMost("zipCode", zipCode, MAX_LENGTH);
    }
}
