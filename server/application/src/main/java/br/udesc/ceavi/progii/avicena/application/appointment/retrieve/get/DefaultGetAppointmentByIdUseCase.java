package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendance;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import java.util.List;

public final class DefaultGetAppointmentByIdUseCase implements GetAppointmentByIdUseCase {

    private final AppointmentGateway appointments;
    private final Attendance attendance;

    public DefaultGetAppointmentByIdUseCase(AppointmentGateway appointments, Attendance attendance) {
        this.appointments = appointments;
        this.attendance = attendance;
    }

    @Override
    public AppointmentOutput execute(AppointmentID id) {
        Appointment appointment =
                appointments.findById(id).orElseThrow(() -> NotFoundException.with(Appointment.class, id));
        return AppointmentOutput.from(appointment, attendance.of(List.of(appointment)));
    }
}
