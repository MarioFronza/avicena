package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.patient.create.CreatePatientUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.create.DefaultCreatePatientUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.delete.DefaultDeletePatientUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.delete.DeletePatientUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.retrieve.get.DefaultGetPatientByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.retrieve.get.GetPatientByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.retrieve.list.DefaultListPatientsUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.retrieve.list.ListPatientsUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.update.DefaultUpdatePatientUseCase;
import br.udesc.ceavi.progii.avicena.application.patient.update.UpdatePatientUseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;

public record PatientUseCaseConfig(
        CreatePatientUseCase create,
        UpdatePatientUseCase update,
        DeletePatientUseCase delete,
        GetPatientByIdUseCase get,
        ListPatientsUseCase list) {

    public static PatientUseCaseConfig of(PatientGateway patients, AppointmentGateway appointments) {
        return new PatientUseCaseConfig(
                new DefaultCreatePatientUseCase(patients),
                new DefaultUpdatePatientUseCase(patients),
                new DefaultDeletePatientUseCase(patients, appointments),
                new DefaultGetPatientByIdUseCase(patients),
                new DefaultListPatientsUseCase(patients));
    }
}
