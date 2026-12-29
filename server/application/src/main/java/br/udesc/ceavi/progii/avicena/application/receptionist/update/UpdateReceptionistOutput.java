package br.udesc.ceavi.progii.avicena.application.receptionist.update;

import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public record UpdateReceptionistOutput(ReceptionistID id) {

    public static UpdateReceptionistOutput from(Receptionist receptionist) {
        return new UpdateReceptionistOutput(receptionist.getId());
    }
}
