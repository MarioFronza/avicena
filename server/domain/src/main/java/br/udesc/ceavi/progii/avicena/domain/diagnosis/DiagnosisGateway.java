package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import java.util.Optional;

public interface DiagnosisGateway {

    Diagnosis create(Diagnosis diagnosis);

    Diagnosis update(Diagnosis diagnosis);

    void deleteById(DiagnosisID id);

    Optional<Diagnosis> findById(DiagnosisID id);

    Optional<Diagnosis> findByAppointment(AppointmentID appointmentId);
}
