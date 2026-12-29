package br.udesc.ceavi.progii.avicena.domain.doctor;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public class Doctor extends AggregateRoot<DoctorID> {

    private Person person;
    private String crm;
    private String specialty;

    private Doctor(DoctorID id, Person person, String crm, String specialty) {
        super(id);
        this.person = person;
        this.crm = crm;
        this.specialty = specialty;
    }

    public static Doctor newDoctor(Person person, String crm, String specialty) {
        return new Doctor(DoctorID.unique(), person, crm, specialty);
    }

    public static Doctor with(DoctorID id, Person person, String crm, String specialty) {
        return new Doctor(id, person, crm, specialty);
    }

    public Doctor update(Person person, String crm, String specialty) {
        this.person = person;
        this.crm = crm;
        this.specialty = specialty;
        return this;
    }

    @Override
    public void validate(ValidationHandler handler) {
        new DoctorValidator(this, handler).validate();
    }

    public Person getPerson() {
        return person;
    }

    public String getCrm() {
        return crm;
    }

    public String getSpecialty() {
        return specialty;
    }
}
