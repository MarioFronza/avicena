package br.udesc.ceavi.progii.avicena.application.receptionist.create;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;

public record CreateReceptionistCommand(Person person, Employment employment) {}
