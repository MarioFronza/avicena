package br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import java.util.Optional;

public final class DefaultGetDiagnosisByAppointmentUseCase implements GetDiagnosisByAppointmentUseCase {

    private final DiagnosisGateway diagnoses;

    public DefaultGetDiagnosisByAppointmentUseCase(DiagnosisGateway diagnoses) {
        this.diagnoses = diagnoses;
    }

    @Override
    public Optional<DiagnosisOutput> execute(AppointmentID appointmentId) {
        return diagnoses.findByAppointment(appointmentId).map(DiagnosisOutput::from);
    }
}
