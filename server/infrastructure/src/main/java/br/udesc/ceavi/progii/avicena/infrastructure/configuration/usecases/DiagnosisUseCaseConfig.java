package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.diagnosis.create.CreateDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.create.DefaultCreateDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.delete.DefaultDeleteDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.delete.DeleteDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.DefaultGeneratePrescriptionUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.GeneratePrescriptionUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get.DefaultGetDiagnosisByAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get.GetDiagnosisByAppointmentUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.update.DefaultUpdateDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.application.diagnosis.update.UpdateDiagnosisUseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.PrescriptionPrinter;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import java.time.Clock;

public record DiagnosisUseCaseConfig(
        CreateDiagnosisUseCase create,
        UpdateDiagnosisUseCase update,
        DeleteDiagnosisUseCase delete,
        GetDiagnosisByAppointmentUseCase getByAppointment,
        GeneratePrescriptionUseCase prescribe) {

    public static DiagnosisUseCaseConfig of(
            DiagnosisGateway diagnoses,
            AppointmentGateway appointments,
            PeopleGateway<Patient, PatientID> patients,
            PeopleGateway<Doctor, DoctorID> doctors,
            UserGateway users,
            PrescriptionPrinter printer,
            Clock clock) {
        return new DiagnosisUseCaseConfig(
                new DefaultCreateDiagnosisUseCase(diagnoses, appointments),
                new DefaultUpdateDiagnosisUseCase(diagnoses),
                new DefaultDeleteDiagnosisUseCase(diagnoses),
                new DefaultGetDiagnosisByAppointmentUseCase(diagnoses),
                new DefaultGeneratePrescriptionUseCase(
                        users, appointments, diagnoses, patients, doctors, printer, clock));
    }
}
