package br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;

public record DiagnosisOutput(
        DiagnosisID id, AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion) {

    public static DiagnosisOutput from(Diagnosis diagnosis) {
        return new DiagnosisOutput(
                diagnosis.getId(),
                diagnosis.getAppointmentId(),
                diagnosis.getVitalSigns(),
                diagnosis.getNotes(),
                diagnosis.getConclusion());
    }
}
