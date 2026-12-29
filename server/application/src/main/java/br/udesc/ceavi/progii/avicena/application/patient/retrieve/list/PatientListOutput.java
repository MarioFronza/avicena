package br.udesc.ceavi.progii.avicena.application.patient.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;

public record PatientListOutput(PatientID id, String name, String cpf, String phone) {

    public static PatientListOutput from(Patient patient) {
        return new PatientListOutput(
                patient.getId(),
                patient.getPerson().name(),
                patient.getPerson().cpf().formatted(),
                patient.getPerson().phone());
    }
}
