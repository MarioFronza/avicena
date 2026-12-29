package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Receptionist(ReceptionistID id, Person person, Employment employment)
        implements PersonRole<ReceptionistID> {

    public static Receptionist newReceptionist(Person person, Employment employment) {
        return new Receptionist(ReceptionistID.unique(), person, employment);
    }

    @Override
    public void validate(ValidationHandler handler) {
        Validator validator = Validator.on(handler);
        person.validate(validator);
        employment.validate(validator);
    }
}
