package br.udesc.ceavi.progii.avicena.application.receptionist.update;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public record UpdateReceptionistCommand(ReceptionistID id, Person person, Employment employment) {}
