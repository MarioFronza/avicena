package br.udesc.ceavi.progii.avicena.application.patient.update;

import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;

public record UpdatePatientOutput(PatientID id) {

    public static UpdatePatientOutput from(Patient patient) {
        return new UpdatePatientOutput(patient.getId());
    }
}
