package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentAPI;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentRequest;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.application.appointment.create.CreateAppointmentCommand;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.ListAppointmentsCommand;
import br.udesc.ceavi.progii.avicena.application.appointment.update.UpdateAppointmentCommand;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.appointment.presenters.AppointmentApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.AppointmentUseCaseConfig;
import java.time.LocalDate;
import java.util.List;

public class AppointmentController implements AppointmentAPI {

    private final AppointmentUseCaseConfig useCases;

    public AppointmentController(AppointmentUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(AppointmentRequest request) {
        return handle(() -> useCases.create()
                .execute(new CreateAppointmentCommand(schedule(request, "Could not schedule the appointment")))
                .id()
                .toString());
    }

    @Override
    public void update(String id, AppointmentRequest request) {
        handle(() -> useCases.update()
                .execute(new UpdateAppointmentCommand(
                        AppointmentID.from(id), schedule(request, "Could not update the appointment"))));
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(AppointmentID.from(id)));
    }

    @Override
    public AppointmentResponse get(String id) {
        return handle(() -> AppointmentApiPresenter.present(useCases.get().execute(AppointmentID.from(id))));
    }

    @Override
    public List<AppointmentSummary> listByDate(LocalDate date) {
        return handle(() -> useCases.list().execute(ListAppointmentsCommand.on(date)).stream()
                .map(AppointmentApiPresenter::present)
                .toList());
    }

    @Override
    public List<AppointmentSummary> listByPatient(String patientId) {
        return handle(() -> useCases.list().execute(ListAppointmentsCommand.of(PatientID.from(patientId))).stream()
                .map(AppointmentApiPresenter::present)
                .toList());
    }

    private static Schedule schedule(AppointmentRequest request, String message) {
        FormInput input = new FormInput();
        Schedule schedule = new Schedule(
                request.scheduledAt(),
                input.reference("patient", request.patientId(), PatientID::from),
                input.reference("doctor", request.doctorId(), DoctorID::from),
                input.reference("nurse", request.nurseId(), NurseID::from),
                request.urgency() == null
                        ? null
                        : UrgencyStatus.valueOf(request.urgency().name()),
                FormInput.text(request.symptoms()));
        input.throwIfError(message);
        return schedule;
    }
}
