package br.udesc.ceavi.progii.avicena.application.appointment.delete;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentStatus;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentStatus.Action;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;

public final class DefaultDeleteAppointmentUseCase implements DeleteAppointmentUseCase {

    private final AppointmentGateway appointments;
    private final DiagnosisGateway diagnoses;

    public DefaultDeleteAppointmentUseCase(AppointmentGateway appointments, DiagnosisGateway diagnoses) {
        this.appointments = appointments;
        this.diagnoses = diagnoses;
    }

    @Override
    public void execute(AppointmentID id) {
        AppointmentStatus.of(diagnoses.findByAppointment(id).isPresent()).require(Action.DELETE);
        appointments.deleteById(id);
    }
}
