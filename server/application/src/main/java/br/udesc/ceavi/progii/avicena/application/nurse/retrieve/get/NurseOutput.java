package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record NurseOutput(NurseID id, Person person, String qualification, Integer trainingHours) {

    public static NurseOutput from(Nurse nurse) {
        return new NurseOutput(nurse.getId(), nurse.getPerson(), nurse.getQualification(), nurse.getTrainingHours());
    }
}
