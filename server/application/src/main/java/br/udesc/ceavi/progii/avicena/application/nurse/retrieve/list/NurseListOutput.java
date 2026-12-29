package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;

public record NurseListOutput(NurseID id, String name, String cpf, String phone) {

    public static NurseListOutput from(Nurse nurse) {
        return new NurseListOutput(
                nurse.getId(),
                nurse.getPerson().name(),
                nurse.getPerson().cpf().formatted(),
                nurse.getPerson().phone());
    }
}
