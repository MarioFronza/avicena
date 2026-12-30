package br.udesc.ceavi.progii.avicena.domain.nurse;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Nurse(NurseID id, Person person, String qualification, Integer trainingHours)
        implements PersonRole<NurseID> {

    private static final int MAX_LENGTH = 255;

    public static Nurse newNurse(Person person, String qualification, Integer trainingHours) {
        return new Nurse(NurseID.unique(), person, qualification, trainingHours);
    }

    @Override
    public void validate(ValidationHandler handler) {
        Validator validator = Validator.on(handler);
        person.validate(validator);
        validator.notBlank("qualification", qualification, MAX_LENGTH).present("trainingHours", trainingHours);
    }
}
