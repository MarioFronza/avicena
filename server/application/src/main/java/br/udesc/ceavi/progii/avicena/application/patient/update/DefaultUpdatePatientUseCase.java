package br.udesc.ceavi.progii.avicena.application.patient.update;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultUpdatePatientUseCase extends UpdatePatientUseCase {

    private final PatientGateway patients;

    public DefaultUpdatePatientUseCase(PatientGateway patients) {
        this.patients = patients;
    }

    @Override
    public UpdatePatientOutput execute(UpdatePatientCommand command) {
        Patient patient = patients.findById(command.id())
                .orElseThrow(() -> NotFoundException.with(Patient.class, command.id()))
                .update(command.person());
        Notification notification = Notification.create();
        patient.validate(notification);
        UniqueCpf.check(command.person().cpf(), patients::findByCpf, patient.getId(), notification);
        notification.throwIfError("Could not update the patient");
        return UpdatePatientOutput.from(patients.update(patient));
    }
}
