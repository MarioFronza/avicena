package br.udesc.ceavi.progii.avicena.api.person;

public record PersonData(String name, String cpf, String phone, MaritalStatus maritalStatus, AddressData address) {}
