package br.udesc.ceavi.progii.avicena.api.diagnosis;

import java.util.Optional;

public interface DiagnosisAPI {

    String create(String appointmentId, DiagnosisRequest request);

    void update(String id, DiagnosisRequest request);

    void delete(String id);

    Optional<DiagnosisResponse> findByAppointment(String appointmentId);

    PrescriptionDocument prescribe(String appointmentId, String userId);
}
