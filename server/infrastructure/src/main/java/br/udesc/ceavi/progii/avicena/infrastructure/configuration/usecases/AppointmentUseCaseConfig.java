package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.appointment.create.CreateAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.create.DefaultCreateAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.delete.DefaultDeleteAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.delete.DeleteAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get.DefaultGetAppointmentByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get.GetAppointmentByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.DefaultListAppointmentsUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.ListAppointmentsUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.update.DefaultUpdateAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.appointment.update.UpdateAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;

public record AppointmentUseCaseConfig(
        CreateAppointmentUseCase create,
        UpdateAppointmentUseCase update,
        DeleteAppointmentUseCase delete,
        GetAppointmentByIdUseCase get,
        ListAppointmentsUseCase list) {

    public static AppointmentUseCaseConfig of(
            AppointmentGateway appointments,
            DiagnosisGateway diagnoses,
            PatientGateway patients,
            DoctorGateway doctors,
            NurseGateway nurses) {
        return new AppointmentUseCaseConfig(
                new DefaultCreateAppointmentUseCase(appointments, patients, doctors, nurses),
                new DefaultUpdateAppointmentUseCase(appointments, patients, doctors, nurses),
                new DefaultDeleteAppointmentUseCase(appointments, diagnoses),
                new DefaultGetAppointmentByIdUseCase(appointments, patients, doctors, nurses),
                new DefaultListAppointmentsUseCase(appointments, patients, doctors, nurses));
    }
}
