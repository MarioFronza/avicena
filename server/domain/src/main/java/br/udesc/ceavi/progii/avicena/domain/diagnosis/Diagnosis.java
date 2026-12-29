package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public class Diagnosis extends AggregateRoot<DiagnosisID> {

    private final AppointmentID appointmentId;
    private VitalSigns vitalSigns;
    private String notes;
    private Conclusion conclusion;

    private Diagnosis(
            DiagnosisID id, AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion) {
        super(id);
        this.appointmentId = appointmentId;
        this.vitalSigns = vitalSigns;
        this.notes = notes;
        this.conclusion = conclusion;
    }

    public static Diagnosis newDiagnosis(
            AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion) {
        return new Diagnosis(DiagnosisID.unique(), appointmentId, vitalSigns, notes, conclusion);
    }

    public static Diagnosis with(
            DiagnosisID id, AppointmentID appointmentId, VitalSigns vitalSigns, String notes, Conclusion conclusion) {
        return new Diagnosis(id, appointmentId, vitalSigns, notes, conclusion);
    }

    public Diagnosis update(VitalSigns vitalSigns, String notes, Conclusion conclusion) {
        this.vitalSigns = vitalSigns;
        this.notes = notes;
        this.conclusion = conclusion;
        return this;
    }

    @Override
    public void validate(ValidationHandler handler) {
        new DiagnosisValidator(this, handler).validate();
    }

    public AppointmentID getAppointmentId() {
        return appointmentId;
    }

    public VitalSigns getVitalSigns() {
        return vitalSigns;
    }

    public String getNotes() {
        return notes;
    }

    public Conclusion getConclusion() {
        return conclusion;
    }
}
