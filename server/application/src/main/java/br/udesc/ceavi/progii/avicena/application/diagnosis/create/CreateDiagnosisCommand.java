package br.udesc.ceavi.progii.avicena.application.diagnosis.create;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;

public record CreateDiagnosisCommand(
        AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion) {}
