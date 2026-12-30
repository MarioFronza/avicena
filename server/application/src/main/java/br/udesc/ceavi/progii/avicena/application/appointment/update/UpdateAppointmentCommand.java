package br.udesc.ceavi.progii.avicena.application.appointment.update;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;

public record UpdateAppointmentCommand(AppointmentID id, Schedule schedule) {}
