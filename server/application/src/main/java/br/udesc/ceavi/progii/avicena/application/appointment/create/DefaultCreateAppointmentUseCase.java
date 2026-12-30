package br.udesc.ceavi.progii.avicena.application.appointment.create;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendance;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public final class DefaultCreateAppointmentUseCase implements CreateAppointmentUseCase {

    private final AppointmentGateway appointments;
    private final Attendance attendance;

    public DefaultCreateAppointmentUseCase(AppointmentGateway appointments, Attendance attendance) {
        this.appointments = appointments;
        this.attendance = attendance;
    }

    @Override
    public CreateAppointmentOutput execute(CreateAppointmentCommand command) {
        Appointment appointment = Appointment.newAppointment(command.schedule());
        Notification notification = Notification.create();
        appointment.validate(notification);
        attendance.validate(command.schedule(), notification);
        notification.throwIfError("Could not schedule the appointment");
        return CreateAppointmentOutput.from(appointments.create(appointment));
    }
}
