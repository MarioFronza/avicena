package br.udesc.ceavi.progii.avicena.application.diagnosis.update;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public final class DefaultUpdateDiagnosisUseCase implements UpdateDiagnosisUseCase {

    private final DiagnosisGateway diagnoses;

    public DefaultUpdateDiagnosisUseCase(DiagnosisGateway diagnoses) {
        this.diagnoses = diagnoses;
    }

    @Override
    public UpdateDiagnosisOutput execute(UpdateDiagnosisCommand command) {
        Diagnosis current = diagnoses
                .findById(command.id())
                .orElseThrow(() -> NotFoundException.with(Diagnosis.class, command.id()));
        Diagnosis diagnosis = new Diagnosis(
                current.id(), current.appointmentId(), command.vitalSigns(), command.notes(), command.conclusion());
        Notification notification = Notification.create();
        diagnosis.validate(notification);
        notification.throwIfError("Could not update the diagnosis");
        return UpdateDiagnosisOutput.from(diagnoses.update(diagnosis));
    }
}
