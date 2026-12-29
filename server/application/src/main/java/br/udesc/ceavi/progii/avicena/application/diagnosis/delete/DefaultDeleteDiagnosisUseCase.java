package br.udesc.ceavi.progii.avicena.application.diagnosis.delete;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;

public final class DefaultDeleteDiagnosisUseCase implements DeleteDiagnosisUseCase {

    private final DiagnosisGateway diagnoses;

    public DefaultDeleteDiagnosisUseCase(DiagnosisGateway diagnoses) {
        this.diagnoses = diagnoses;
    }

    @Override
    public void execute(DiagnosisID id) {
        diagnoses.deleteById(id);
    }
}
