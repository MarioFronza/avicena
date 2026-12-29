package br.udesc.ceavi.progii.avicena.domain.patient;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.person.PersonValidator;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public class Patient extends AggregateRoot<PatientID> {

    private Person person;

    private Patient(PatientID id, Person person) {
        super(id);
        this.person = person;
    }

    public static Patient newPatient(Person person) {
        return new Patient(PatientID.unique(), person);
    }

    public static Patient with(PatientID id, Person person) {
        return new Patient(id, person);
    }

    public Patient update(Person person) {
        this.person = person;
        return this;
    }

    @Override
    public void validate(ValidationHandler handler) {
        new PersonValidator(person, handler).validate();
    }

    public Person getPerson() {
        return person;
    }
}
