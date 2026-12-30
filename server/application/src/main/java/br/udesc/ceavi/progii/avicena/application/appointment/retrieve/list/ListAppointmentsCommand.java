package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public record ListAppointmentsCommand(Function<AppointmentGateway, List<Appointment>> find) {

    public static ListAppointmentsCommand on(LocalDate date) {
        return new ListAppointmentsCommand(gateway -> gateway.findByDate(date));
    }

    public static ListAppointmentsCommand of(PatientID patientId) {
        return new ListAppointmentsCommand(gateway -> gateway.findByPatient(patientId));
    }
}
