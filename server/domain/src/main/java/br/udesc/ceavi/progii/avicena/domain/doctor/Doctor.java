package br.udesc.ceavi.progii.avicena.domain.doctor;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Doctor(DoctorID id, Person person, String crm, String specialty) implements PersonRole<DoctorID> {

    private static final int MAX_LENGTH = 255;

    public static Doctor newDoctor(Person person, String crm, String specialty) {
        return new Doctor(DoctorID.unique(), person, crm, specialty);
    }

    @Override
    public void validate(ValidationHandler handler) {
        Validator validator = Validator.on(handler);
        person.validate(validator);
        validator.notBlank("crm", crm, MAX_LENGTH).notBlank("specialty", specialty, MAX_LENGTH);
    }
}
