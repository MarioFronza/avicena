package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;

public class DefaultGetNurseByIdUseCase extends GetNurseByIdUseCase {

    private final NurseGateway nurses;

    public DefaultGetNurseByIdUseCase(NurseGateway nurses) {
        this.nurses = nurses;
    }

    @Override
    public NurseOutput execute(NurseID id) {
        return nurses.findById(id).map(NurseOutput::from).orElseThrow(() -> NotFoundException.with(Nurse.class, id));
    }
}
