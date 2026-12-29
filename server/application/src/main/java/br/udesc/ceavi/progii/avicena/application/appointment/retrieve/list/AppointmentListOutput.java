package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import java.time.LocalDateTime;

public record AppointmentListOutput(
        AppointmentID id,
        LocalDateTime scheduledAt,
        String patientName,
        String doctorName,
        String nurseName,
        UrgencyStatus urgency,
        String symptoms) {

    public static AppointmentListOutput from(Appointment appointment, Attendees attendees) {
        return new AppointmentListOutput(
                appointment.getId(),
                appointment.getScheduledAt(),
                attendees.patient(appointment.getPatientId()),
                attendees.doctor(appointment.getDoctorId()),
                attendees.nurse(appointment.getNurseId()),
                appointment.getSchedule().urgency(),
                appointment.getSchedule().symptoms());
    }
}
