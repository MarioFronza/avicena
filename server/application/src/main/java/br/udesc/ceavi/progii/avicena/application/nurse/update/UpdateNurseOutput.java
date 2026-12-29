package br.udesc.ceavi.progii.avicena.application.nurse.update;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;

public record UpdateNurseOutput(NurseID id) {

    public static UpdateNurseOutput from(Nurse nurse) {
        return new UpdateNurseOutput(nurse.getId());
    }
}
