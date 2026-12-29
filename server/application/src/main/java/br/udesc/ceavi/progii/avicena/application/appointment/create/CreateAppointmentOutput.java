package br.udesc.ceavi.progii.avicena.application.appointment.create;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;

public record CreateAppointmentOutput(AppointmentID id) {

    public static CreateAppointmentOutput from(Appointment appointment) {
        return new CreateAppointmentOutput(appointment.getId());
    }
}
