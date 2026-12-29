package br.udesc.ceavi.progii.avicena.application.diagnosis.update;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;

public record UpdateDiagnosisOutput(DiagnosisID id) {

    public static UpdateDiagnosisOutput from(Diagnosis diagnosis) {
        return new UpdateDiagnosisOutput(diagnosis.getId());
    }
}
