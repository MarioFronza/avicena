package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendance;
import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import java.util.List;

public final class DefaultListAppointmentsUseCase implements ListAppointmentsUseCase {

    private final AppointmentGateway appointments;
    private final Attendance attendance;

    public DefaultListAppointmentsUseCase(AppointmentGateway appointments, Attendance attendance) {
        this.appointments = appointments;
        this.attendance = attendance;
    }

    @Override
    public List<AppointmentListOutput> execute(ListAppointmentsCommand command) {
        List<Appointment> found = command.find().apply(appointments);
        Attendees attendees = attendance.of(found);
        return found.stream()
                .map(appointment -> AppointmentListOutput.from(appointment, attendees))
                .toList();
    }
}
