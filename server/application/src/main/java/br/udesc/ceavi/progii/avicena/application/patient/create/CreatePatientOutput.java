package br.udesc.ceavi.progii.avicena.application.patient.create;

import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;

public record CreatePatientOutput(PatientID id) {

    public static CreatePatientOutput from(Patient patient) {
        return new CreatePatientOutput(patient.getId());
    }
}
