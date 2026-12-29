package br.udesc.ceavi.progii.avicena.application.appointment.delete;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;

public class DefaultDeleteAppointmentUseCase extends DeleteAppointmentUseCase {

    private final AppointmentGateway appointments;
    private final DiagnosisGateway diagnoses;

    public DefaultDeleteAppointmentUseCase(AppointmentGateway appointments, DiagnosisGateway diagnoses) {
        this.appointments = appointments;
        this.diagnoses = diagnoses;
    }

    @Override
    public void execute(AppointmentID id) {
        if (diagnoses.findByAppointment(id).isPresent())
            throw DomainException.with("The appointment has a diagnosis; delete the diagnosis first");
        appointments.deleteById(id);
    }
}
