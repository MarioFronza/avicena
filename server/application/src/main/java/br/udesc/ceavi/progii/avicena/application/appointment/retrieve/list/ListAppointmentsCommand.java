package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDate;

public record ListAppointmentsCommand(LocalDate date, PatientID patientId) {

    public static ListAppointmentsCommand on(LocalDate date) {
        return new ListAppointmentsCommand(date, null);
    }

    public static ListAppointmentsCommand of(PatientID patientId) {
        return new ListAppointmentsCommand(null, patientId);
    }
}
