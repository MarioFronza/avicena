package br.udesc.ceavi.progii.avicena.application.nurse.create;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;

public record CreateNurseOutput(NurseID id) {

    public static CreateNurseOutput from(Nurse nurse) {
        return new CreateNurseOutput(nurse.getId());
    }
}
