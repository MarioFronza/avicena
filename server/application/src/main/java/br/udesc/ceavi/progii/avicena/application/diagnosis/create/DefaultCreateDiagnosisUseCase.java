package br.udesc.ceavi.progii.avicena.application.diagnosis.create;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreateDiagnosisUseCase extends CreateDiagnosisUseCase {

    private final DiagnosisGateway diagnoses;
    private final AppointmentGateway appointments;

    public DefaultCreateDiagnosisUseCase(DiagnosisGateway diagnoses, AppointmentGateway appointments) {
        this.diagnoses = diagnoses;
        this.appointments = appointments;
    }

    @Override
    public CreateDiagnosisOutput execute(CreateDiagnosisCommand command) {
        Diagnosis diagnosis = Diagnosis.newDiagnosis(
                command.appointmentId(), command.vitalSigns(), command.notes(), command.conclusion());
        Notification notification = Notification.create();
        diagnosis.validate(notification);
        notification.throwIfError("Could not record the diagnosis");
        if (appointments.findById(command.appointmentId()).isEmpty())
            throw NotFoundException.with(Appointment.class, command.appointmentId());
        if (diagnoses.findByAppointment(command.appointmentId()).isPresent())
            throw DomainException.with("The appointment already has a diagnosis");
        return CreateDiagnosisOutput.from(diagnoses.create(diagnosis));
    }
}
