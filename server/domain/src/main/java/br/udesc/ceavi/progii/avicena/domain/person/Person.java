package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.util.Optional;

public record Person(String name, Cpf cpf, String phone, Address address, MaritalStatus maritalStatus)
        implements ValueObject {

    static final int MAX_LENGTH = 255;

    public void validate(Validator validator) {
        validator
                .notBlank("name", name, MAX_LENGTH)
                .check(cpf != null && cpf.isValid(), "cpf", "must be a valid CPF")
                .notBlank("phone", phone, MAX_LENGTH)
                .notNull("maritalStatus", maritalStatus);
        Optional.ofNullable(address).ifPresent(present -> present.validate(validator));
    }
}
