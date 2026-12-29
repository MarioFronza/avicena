package br.udesc.ceavi.progii.avicena.domain.doctor;

import br.udesc.ceavi.progii.avicena.domain.person.PersonValidator;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class DoctorValidator extends Validator {

    private static final int MAX_LENGTH = 255;

    private final Doctor doctor;
    private final ValidationHandler handler;

    public DoctorValidator(Doctor doctor, ValidationHandler handler) {
        super(handler);
        this.doctor = doctor;
        this.handler = handler;
    }

    @Override
    public void validate() {
        new PersonValidator(doctor.getPerson(), handler).validate();
        notBlank("crm", doctor.getCrm(), MAX_LENGTH);
        notBlank("specialty", doctor.getSpecialty(), MAX_LENGTH);
    }
}
