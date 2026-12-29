package br.udesc.ceavi.progii.avicena.application.receptionist.create;

import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public record CreateReceptionistOutput(ReceptionistID id) {

    public static CreateReceptionistOutput from(Receptionist receptionist) {
        return new CreateReceptionistOutput(receptionist.getId());
    }
}
