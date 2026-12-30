package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;

public record AppointmentOutput(
        AppointmentID id, Schedule schedule, String patientName, String doctorName, String nurseName) {

    public static AppointmentOutput from(Appointment appointment, Attendees attendees) {
        Schedule schedule = appointment.schedule();
        return new AppointmentOutput(
                appointment.id(),
                schedule,
                attendees.patientOf(schedule),
                attendees.doctorOf(schedule),
                attendees.nurseOf(schedule));
    }
}
