package br.udesc.ceavi.progii.avicena.application.nurse.create;

import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record CreateNurseCommand(Person person, String qualification, Integer trainingHours) {}
