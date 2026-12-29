package br.udesc.ceavi.progii.avicena.api.nurse;

import br.udesc.ceavi.progii.avicena.api.person.PersonData;

public record NurseResponse(String id, PersonData person, String qualification, String trainingHours) {}
