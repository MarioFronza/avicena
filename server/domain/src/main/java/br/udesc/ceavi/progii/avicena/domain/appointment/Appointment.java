package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public record Appointment(AppointmentID id, Schedule schedule) implements AggregateRoot<AppointmentID> {

    public static Appointment newAppointment(Schedule schedule) {
        return new Appointment(AppointmentID.unique(), schedule);
    }

    @Override
    public void validate(ValidationHandler handler) {
        schedule.validate(Validator.on(handler));
    }
}
