package br.udesc.ceavi.progii.avicena.application.doctor.create;

import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record CreateDoctorCommand(Person person, String crm, String specialty) {}
