package br.udesc.ceavi.progii.avicena.api.doctor;

import br.udesc.ceavi.progii.avicena.api.person.PersonData;

public record DoctorRequest(PersonData person, String crm, String specialty) {}
