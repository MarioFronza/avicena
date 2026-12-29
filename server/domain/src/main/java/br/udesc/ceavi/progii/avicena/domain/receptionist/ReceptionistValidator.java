package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.person.PersonValidator;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class ReceptionistValidator extends Validator {

    private static final int LABOR_CARD_LENGTH = 20;

    private final Receptionist receptionist;
    private final ValidationHandler handler;

    public ReceptionistValidator(Receptionist receptionist, ValidationHandler handler) {
        super(handler);
        this.receptionist = receptionist;
        this.handler = handler;
    }

    @Override
    public void validate() {
        new PersonValidator(receptionist.getPerson(), handler).validate();
        Employment employment = receptionist.getEmployment();
        notNull("workHours", employment.workHours());
        notNegative("workHours", employment.workHours());
        notNull("salary", employment.salary());
        notNegative("salary", employment.salary());
        notNull("overtimeHours", employment.overtimeHours());
        notNegative("overtimeHours", employment.overtimeHours());
        notBlank("laborCardNumber", employment.laborCardNumber(), LABOR_CARD_LENGTH);
    }
}
