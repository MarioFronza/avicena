package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public class DefaultGetReceptionistByIdUseCase extends GetReceptionistByIdUseCase {

    private final ReceptionistGateway receptionists;

    public DefaultGetReceptionistByIdUseCase(ReceptionistGateway receptionists) {
        this.receptionists = receptionists;
    }

    @Override
    public ReceptionistOutput execute(ReceptionistID id) {
        return receptionists
                .findById(id)
                .map(ReceptionistOutput::from)
                .orElseThrow(() -> NotFoundException.with(Receptionist.class, id));
    }
}
