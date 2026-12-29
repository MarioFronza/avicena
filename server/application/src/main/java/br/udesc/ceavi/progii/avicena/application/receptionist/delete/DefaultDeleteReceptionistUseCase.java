package br.udesc.ceavi.progii.avicena.application.receptionist.delete;

import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public class DefaultDeleteReceptionistUseCase extends DeleteReceptionistUseCase {

    private final ReceptionistGateway receptionists;

    public DefaultDeleteReceptionistUseCase(ReceptionistGateway receptionists) {
        this.receptionists = receptionists;
    }

    @Override
    public void execute(ReceptionistID id) {
        receptionists.deleteById(id);
    }
}
