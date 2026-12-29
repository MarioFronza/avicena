package br.udesc.ceavi.progii.avicena.application.diagnosis.prescription;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;

public record GeneratePrescriptionCommand(AppointmentID appointmentId, UserID requestedBy) {}
