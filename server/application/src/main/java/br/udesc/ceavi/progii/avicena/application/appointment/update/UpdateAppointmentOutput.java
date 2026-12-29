package br.udesc.ceavi.progii.avicena.application.appointment.update;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;

public record UpdateAppointmentOutput(AppointmentID id) {

    public static UpdateAppointmentOutput from(Appointment appointment) {
        return new UpdateAppointmentOutput(appointment.getId());
    }
}
