package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;

public record Address(
        String street, Integer number, String complement, String neighborhood, String city, String zipCode)
        implements ValueObject {}
