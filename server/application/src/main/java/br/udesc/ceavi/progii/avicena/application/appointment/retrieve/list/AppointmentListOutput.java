package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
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
        Schedule schedule = appointment.schedule();
        return new AppointmentListOutput(
                appointment.id(),
                schedule.scheduledAt(),
                attendees.patientOf(schedule),
                attendees.doctorOf(schedule),
                attendees.nurseOf(schedule),
                schedule.urgency(),
                schedule.symptoms());
    }
}
