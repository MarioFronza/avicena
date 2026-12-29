package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisAPI;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisRequest;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisResponse;
import br.udesc.ceavi.progii.avicena.api.diagnosis.PrescriptionDocument;
import br.udesc.ceavi.progii.avicena.application.diagnosis.create.CreateDiagnosisCommand;
import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.GeneratePrescriptionCommand;
import br.udesc.ceavi.progii.avicena.application.diagnosis.prescription.GeneratePrescriptionOutput;
import br.udesc.ceavi.progii.avicena.application.diagnosis.update.UpdateDiagnosisCommand;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.DiagnosisUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.diagnosis.presenters.DiagnosisApiPresenter;
import java.util.Optional;

public class DiagnosisController implements DiagnosisAPI {

    private final DiagnosisUseCaseConfig useCases;

    public DiagnosisController(DiagnosisUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(String appointmentId, DiagnosisRequest request) {
        return handle(() -> {
            FormInput input = new FormInput();
            VitalSigns vitalSigns = DiagnosisApiPresenter.toVitalSigns(request, input);
            input.throwIfError("Could not record the diagnosis");
            return useCases.create()
                    .execute(new CreateDiagnosisCommand(
                            AppointmentID.from(appointmentId),
                            vitalSigns,
                            FormInput.text(request.notes()),
                            DiagnosisApiPresenter.toConclusion(request)))
                    .id()
                    .toString();
        });
    }

    @Override
    public void update(String id, DiagnosisRequest request) {
        handle(() -> {
            FormInput input = new FormInput();
            VitalSigns vitalSigns = DiagnosisApiPresenter.toVitalSigns(request, input);
            input.throwIfError("Could not update the diagnosis");
            useCases.update()
                    .execute(new UpdateDiagnosisCommand(
                            DiagnosisID.from(id),
                            vitalSigns,
                            FormInput.text(request.notes()),
                            DiagnosisApiPresenter.toConclusion(request)));
        });
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(DiagnosisID.from(id)));
    }

    @Override
    public Optional<DiagnosisResponse> findByAppointment(String appointmentId) {
        return handle(() -> useCases.getByAppointment()
                .execute(AppointmentID.from(appointmentId))
                .map(DiagnosisApiPresenter::present));
    }

    @Override
    public PrescriptionDocument prescribe(String appointmentId, String userId) {
        return handle(() -> {
            GeneratePrescriptionOutput output = useCases.prescribe()
                    .execute(new GeneratePrescriptionCommand(AppointmentID.from(appointmentId), UserID.from(userId)));
            return new PrescriptionDocument(output.fileName(), output.document());
        });
    }
}
