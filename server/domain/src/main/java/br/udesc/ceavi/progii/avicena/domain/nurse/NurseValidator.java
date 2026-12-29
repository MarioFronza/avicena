package br.udesc.ceavi.progii.avicena.domain.nurse;

import br.udesc.ceavi.progii.avicena.domain.person.PersonValidator;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class NurseValidator extends Validator {

    private static final int MAX_LENGTH = 255;

    private final Nurse nurse;
    private final ValidationHandler handler;

    public NurseValidator(Nurse nurse, ValidationHandler handler) {
        super(handler);
        this.nurse = nurse;
        this.handler = handler;
    }

    @Override
    public void validate() {
        new PersonValidator(nurse.getPerson(), handler).validate();
        notBlank("qualification", nurse.getQualification(), MAX_LENGTH);
        notNull("trainingHours", nurse.getTrainingHours());
        notNegative("trainingHours", nurse.getTrainingHours());
    }
}
