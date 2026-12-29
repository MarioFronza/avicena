package br.udesc.ceavi.progii.avicena.application.appointment.update;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendance;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public final class DefaultUpdateAppointmentUseCase implements UpdateAppointmentUseCase {

    private final AppointmentGateway appointments;
    private final Attendance attendance;

    public DefaultUpdateAppointmentUseCase(AppointmentGateway appointments, Attendance attendance) {
        this.appointments = appointments;
        this.attendance = attendance;
    }

    @Override
    public UpdateAppointmentOutput execute(UpdateAppointmentCommand command) {
        appointments.findById(command.id()).orElseThrow(() -> NotFoundException.with(Appointment.class, command.id()));
        Appointment appointment = new Appointment(command.id(), command.schedule());
        Notification notification = Notification.create();
        appointment.validate(notification);
        attendance.validate(command.schedule(), notification);
        notification.throwIfError("Could not update the appointment");
        return UpdateAppointmentOutput.from(appointments.update(appointment));
    }
}
