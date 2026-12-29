package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public record ReceptionistListOutput(ReceptionistID id, String name, String cpf, String phone) {

    public static ReceptionistListOutput from(Receptionist receptionist) {
        return new ReceptionistListOutput(
                receptionist.getId(),
                receptionist.getPerson().name(),
                receptionist.getPerson().cpf().formatted(),
                receptionist.getPerson().phone());
    }
}
