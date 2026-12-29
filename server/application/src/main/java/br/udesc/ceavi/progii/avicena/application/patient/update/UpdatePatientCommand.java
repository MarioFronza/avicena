package br.udesc.ceavi.progii.avicena.application.patient.update;

import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record UpdatePatientCommand(PatientID id, Person person) {}
