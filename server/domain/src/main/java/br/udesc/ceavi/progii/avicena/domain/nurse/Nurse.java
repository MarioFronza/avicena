package br.udesc.ceavi.progii.avicena.domain.nurse;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public class Nurse extends AggregateRoot<NurseID> {

    private Person person;
    private String qualification;
    private Integer trainingHours;

    private Nurse(NurseID id, Person person, String qualification, Integer trainingHours) {
        super(id);
        this.person = person;
        this.qualification = qualification;
        this.trainingHours = trainingHours;
    }

    public static Nurse newNurse(Person person, String qualification, Integer trainingHours) {
        return new Nurse(NurseID.unique(), person, qualification, trainingHours);
    }

    public static Nurse with(NurseID id, Person person, String qualification, Integer trainingHours) {
        return new Nurse(id, person, qualification, trainingHours);
    }

    public Nurse update(Person person, String qualification, Integer trainingHours) {
        this.person = person;
        this.qualification = qualification;
        this.trainingHours = trainingHours;
        return this;
    }

    @Override
    public void validate(ValidationHandler handler) {
        new NurseValidator(this, handler).validate();
    }

    public Person getPerson() {
        return person;
    }

    public String getQualification() {
        return qualification;
    }

    public Integer getTrainingHours() {
        return trainingHours;
    }
}
