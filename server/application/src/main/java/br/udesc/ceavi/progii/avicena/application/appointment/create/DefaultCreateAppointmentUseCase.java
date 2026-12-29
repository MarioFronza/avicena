package br.udesc.ceavi.progii.avicena.application.appointment.create;

import br.udesc.ceavi.progii.avicena.application.appointment.AttendeesValidator;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreateAppointmentUseCase extends CreateAppointmentUseCase {

    private final AppointmentGateway appointments;
    private final PatientGateway patients;
    private final DoctorGateway doctors;
    private final NurseGateway nurses;

    public DefaultCreateAppointmentUseCase(
            AppointmentGateway appointments, PatientGateway patients, DoctorGateway doctors, NurseGateway nurses) {
        this.appointments = appointments;
        this.patients = patients;
        this.doctors = doctors;
        this.nurses = nurses;
    }

    @Override
    public CreateAppointmentOutput execute(CreateAppointmentCommand command) {
        Appointment appointment = Appointment.newAppointment(command.schedule());
        Notification notification = Notification.create();
        appointment.validate(notification);
        new AttendeesValidator(command.schedule(), patients, doctors, nurses, notification).validate();
        notification.throwIfError("Could not schedule the appointment");
        return CreateAppointmentOutput.from(appointments.create(appointment));
    }
}
