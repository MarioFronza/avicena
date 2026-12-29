package br.udesc.ceavi.progii.avicena.application.patient.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record PatientOutput(PatientID id, Person person) {

    public static PatientOutput from(Patient patient) {
        return new PatientOutput(patient.getId(), patient.getPerson());
    }
}
