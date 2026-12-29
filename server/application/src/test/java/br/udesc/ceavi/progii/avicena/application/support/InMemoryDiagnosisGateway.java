package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;
import java.util.Optional;

public class InMemoryDiagnosisGateway extends InMemoryGateway<Diagnosis, DiagnosisID> implements DiagnosisGateway {

    public InMemoryDiagnosisGateway() {
        super(row -> Diagnosis.with(
                row.getId(), row.getAppointmentId(), row.getVitalSigns(), row.getNotes(), row.getConclusion()));
    }

    @Override
    public Optional<Diagnosis> findByAppointment(AppointmentID appointmentId) {
        return first(row -> row.getAppointmentId().equals(appointmentId));
    }
}
