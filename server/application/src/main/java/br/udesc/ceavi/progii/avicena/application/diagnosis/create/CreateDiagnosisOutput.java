package br.udesc.ceavi.progii.avicena.application.diagnosis.create;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;

public record CreateDiagnosisOutput(DiagnosisID id) {

    public static CreateDiagnosisOutput from(Diagnosis diagnosis) {
        return new CreateDiagnosisOutput(diagnosis.getId());
    }
}
