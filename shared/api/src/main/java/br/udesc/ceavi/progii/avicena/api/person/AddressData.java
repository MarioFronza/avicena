package br.udesc.ceavi.progii.avicena.api.person;

public record AddressData(
        String street, String number, String complement, String neighborhood, String city, String zipCode) {}
