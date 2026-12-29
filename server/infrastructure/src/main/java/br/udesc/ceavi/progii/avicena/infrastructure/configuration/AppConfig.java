package br.udesc.ceavi.progii.avicena.infrastructure.configuration;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.PrescriptionPrinter;
import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.AppointmentController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.DiagnosisController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.DoctorController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.NurseController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.PatientController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.ReceptionistController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.SessionController;
import br.udesc.ceavi.progii.avicena.infrastructure.api.controllers.UserController;
import br.udesc.ceavi.progii.avicena.infrastructure.appointment.AppointmentPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.AppointmentUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.DiagnosisUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.DoctorUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.NurseUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.PatientUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.ReceptionistUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.UserUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.diagnosis.DiagnosisPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.DoctorPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.nurse.NursePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.PatientPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.receptionist.ReceptionistPostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.user.UserPostgresGateway;
import java.time.Clock;
import org.jooq.DSLContext;

public final class AppConfig {

    private AppConfig() {}

    public static AvicenaApi api(DSLContext dsl, PasswordHasher hasher, PrescriptionPrinter printer, Clock clock) {
        var patients = new PatientPostgresGateway(dsl);
        var doctors = new DoctorPostgresGateway(dsl);
        var nurses = new NursePostgresGateway(dsl);
        var receptionists = new ReceptionistPostgresGateway(dsl);
        var appointments = new AppointmentPostgresGateway(dsl);
        var diagnoses = new DiagnosisPostgresGateway(dsl);
        var users = new UserPostgresGateway(dsl);
        var userUseCases = UserUseCaseConfig.of(users, hasher);
        return new AvicenaApi(
                new SessionController(userUseCases.createSession()),
                new UserController(userUseCases),
                new PatientController(PatientUseCaseConfig.of(patients, appointments)),
                new DoctorController(DoctorUseCaseConfig.of(doctors, appointments)),
                new NurseController(NurseUseCaseConfig.of(nurses, appointments)),
                new ReceptionistController(ReceptionistUseCaseConfig.of(receptionists)),
                new AppointmentController(
                        AppointmentUseCaseConfig.of(appointments, diagnoses, patients, doctors, nurses)),
                new DiagnosisController(
                        DiagnosisUseCaseConfig.of(diagnoses, appointments, patients, doctors, users, printer, clock)));
    }
}
