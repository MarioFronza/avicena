package br.udesc.ceavi.progii.avicena.application.patient.create;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreatePatientUseCase extends CreatePatientUseCase {

    private final PatientGateway patients;

    public DefaultCreatePatientUseCase(PatientGateway patients) {
        this.patients = patients;
    }

    @Override
    public CreatePatientOutput execute(CreatePatientCommand command) {
        Patient patient = Patient.newPatient(command.person());
        Notification notification = Notification.create();
        patient.validate(notification);
        UniqueCpf.check(command.person().cpf(), patients::findByCpf, patient.getId(), notification);
        notification.throwIfError("Could not create the patient");
        return CreatePatientOutput.from(patients.create(patient));
    }
}
