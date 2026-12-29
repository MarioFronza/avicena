package br.udesc.ceavi.progii.avicena.api.patient;

import br.udesc.ceavi.progii.avicena.api.person.PersonData;

public record PatientResponse(String id, PersonData person) {}
