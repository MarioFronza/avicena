package br.udesc.ceavi.progii.avicena.api.doctor;

import br.udesc.ceavi.progii.avicena.api.person.PersonData;

public record DoctorResponse(String id, PersonData person, String crm, String specialty) {}
