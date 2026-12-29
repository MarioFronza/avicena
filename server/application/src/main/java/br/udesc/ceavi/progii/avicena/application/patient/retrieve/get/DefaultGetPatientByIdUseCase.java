package br.udesc.ceavi.progii.avicena.application.patient.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;

public class DefaultGetPatientByIdUseCase extends GetPatientByIdUseCase {

    private final PatientGateway patients;

    public DefaultGetPatientByIdUseCase(PatientGateway patients) {
        this.patients = patients;
    }

    @Override
    public PatientOutput execute(PatientID id) {
        return patients.findById(id)
                .map(PatientOutput::from)
                .orElseThrow(() -> NotFoundException.with(Patient.class, id));
    }
}
