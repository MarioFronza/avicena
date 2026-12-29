package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;
import java.util.Optional;

public final class InMemoryDiagnosisGateway implements DiagnosisGateway {

    private final Rows<Diagnosis, DiagnosisID> rows = new Rows<>();

    @Override
    public Diagnosis create(Diagnosis diagnosis) {
        return rows.create(diagnosis);
    }

    @Override
    public Diagnosis update(Diagnosis diagnosis) {
        return rows.update(diagnosis);
    }

    @Override
    public void deleteById(DiagnosisID id) {
        rows.delete(id);
    }

    @Override
    public Optional<Diagnosis> findById(DiagnosisID id) {
        return rows.find(id);
    }

    @Override
    public Optional<Diagnosis> findByAppointment(AppointmentID appointmentId) {
        return rows.first(row -> row.appointmentId().equals(appointmentId));
    }
}
