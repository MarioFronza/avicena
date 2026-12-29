package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class AppointmentValidator extends Validator {

    private static final int MAX_LENGTH = 255;

    private final Schedule schedule;

    public AppointmentValidator(Schedule schedule, ValidationHandler handler) {
        super(handler);
        this.schedule = schedule;
    }

    @Override
    public void validate() {
        notNull("scheduledAt", schedule.scheduledAt());
        notNull("patient", schedule.patientId());
        if (schedule.doctorId() == null && schedule.nurseId() == null)
            error("doctor", "or a nurse must attend the appointment");
        notNull("urgency", schedule.urgency());
        atMost("symptoms", schedule.symptoms(), MAX_LENGTH);
    }
}
