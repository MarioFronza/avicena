package br.udesc.ceavi.progii.avicena.application.nurse.update;

import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record UpdateNurseCommand(NurseID id, Person person, String qualification, Integer trainingHours) {}
