package br.udesc.ceavi.progii.avicena.application.doctor.update;

import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record UpdateDoctorCommand(DoctorID id, Person person, String crm, String specialty) {}
