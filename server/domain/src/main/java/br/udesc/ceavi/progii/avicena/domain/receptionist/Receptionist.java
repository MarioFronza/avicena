package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public class Receptionist extends AggregateRoot<ReceptionistID> {

    private Person person;
    private Employment employment;

    private Receptionist(ReceptionistID id, Person person, Employment employment) {
        super(id);
        this.person = person;
        this.employment = employment;
    }

    public static Receptionist newReceptionist(Person person, Employment employment) {
        return new Receptionist(ReceptionistID.unique(), person, employment);
    }

    public static Receptionist with(ReceptionistID id, Person person, Employment employment) {
        return new Receptionist(id, person, employment);
    }

    public Receptionist update(Person person, Employment employment) {
        this.person = person;
        this.employment = employment;
        return this;
    }

    @Override
    public void validate(ValidationHandler handler) {
        new ReceptionistValidator(this, handler).validate();
    }

    public Person getPerson() {
        return person;
    }

    public Employment getEmployment() {
        return employment;
    }
}
