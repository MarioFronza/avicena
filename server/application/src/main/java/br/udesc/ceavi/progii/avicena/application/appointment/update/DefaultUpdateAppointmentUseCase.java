package br.udesc.ceavi.progii.avicena.application.appointment.update;

import br.udesc.ceavi.progii.avicena.application.appointment.AttendeesValidator;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultUpdateAppointmentUseCase extends UpdateAppointmentUseCase {

    private final AppointmentGateway appointments;
    private final PatientGateway patients;
    private final DoctorGateway doctors;
    private final NurseGateway nurses;

    public DefaultUpdateAppointmentUseCase(
            AppointmentGateway appointments, PatientGateway patients, DoctorGateway doctors, NurseGateway nurses) {
        this.appointments = appointments;
        this.patients = patients;
        this.doctors = doctors;
        this.nurses = nurses;
    }

    @Override
    public UpdateAppointmentOutput execute(UpdateAppointmentCommand command) {
        Appointment appointment = appointments
                .findById(command.id())
                .orElseThrow(() -> NotFoundException.with(Appointment.class, command.id()))
                .update(command.schedule());
        Notification notification = Notification.create();
        appointment.validate(notification);
        new AttendeesValidator(command.schedule(), patients, doctors, nurses, notification).validate();
        notification.throwIfError("Could not update the appointment");
        return UpdateAppointmentOutput.from(appointments.update(appointment));
    }
}
