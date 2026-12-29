package br.udesc.ceavi.progii.avicena.infrastructure.configuration;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.application.appointment.Attendance;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.PrescriptionPrinter;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.AppointmentController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.DiagnosisController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.PeopleController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.SessionController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.UserController;
import br.udesc.ceavi.progii.avicena.infrastructure.appointment.AppointmentPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.AppointmentUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.DiagnosisUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.PeopleUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.UserUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.diagnosis.DiagnosisPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.DoctorPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.presenters.DoctorApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.nurse.NursePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.nurse.presenters.NurseApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.presenters.PatientApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.receptionist.ReceptionistPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.receptionist.presenters.ReceptionistApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.user.UserPostgresGateway;
import java.time.Clock;
import org.jooq.DSLContext;

public final class AppConfig {

    private AppConfig() {}

    public static AvicenaApi api(DSLContext dsl, PasswordHasher hasher, PrescriptionPrinter printer, Clock clock) {
        var patients = PatientPostgresGateway.using(dsl);
        var doctors = DoctorPostgresGateway.using(dsl);
        var nurses = NursePostgresGateway.using(dsl);
        var receptionists = ReceptionistPostgresGateway.using(dsl);
        var appointments = new AppointmentPostgresGateway(dsl);
        var diagnoses = new DiagnosisPostgresGateway(dsl);
        var users = new UserPostgresGateway(dsl);
        var userUseCases = UserUseCaseConfig.of(users, hasher);
        return new AvicenaApi(
                new SessionController(userUseCases.createSession()),
                new UserController(userUseCases),
                new PeopleController<>(
                        "patient",
                        PeopleUseCaseConfig.of(Patient.class, patients, appointments::existsByPatient),
                        PatientApiPresenter.PRESENTER),
                new PeopleController<>(
                        "doctor",
                        PeopleUseCaseConfig.of(Doctor.class, doctors, appointments::existsByDoctor),
                        DoctorApiPresenter.PRESENTER),
                new PeopleController<>(
                        "nurse",
                        PeopleUseCaseConfig.of(Nurse.class, nurses, appointments::existsByNurse),
                        NurseApiPresenter.PRESENTER),
                new PeopleController<>(
                        "receptionist",
                        PeopleUseCaseConfig.of(Receptionist.class, receptionists, id -> false),
                        ReceptionistApiPresenter.PRESENTER),
                new AppointmentController(AppointmentUseCaseConfig.of(
                        appointments, diagnoses, new Attendance(patients, doctors, nurses))),
                new DiagnosisController(
                        DiagnosisUseCaseConfig.of(diagnoses, appointments, patients, doctors, users, printer, clock)));
    }
}
