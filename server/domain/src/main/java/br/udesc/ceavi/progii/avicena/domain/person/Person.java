package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;

public record Person(String name, Cpf cpf, String phone, Address address, MaritalStatus maritalStatus)
        implements ValueObject {}
