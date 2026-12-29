package br.udesc.ceavi.progii.avicena.domain.patient;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Patient(PatientID id, Person person) implements PersonRole<PatientID> {

    public static Patient newPatient(Person person) {
        return new Patient(PatientID.unique(), person);
    }

    @Override
    public void validate(ValidationHandler handler) {
        Validator validator = Validator.on(handler);
        person.validate(validator);
    }
}
