package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;

public record DoctorListOutput(DoctorID id, String name, String cpf, String phone) {

    public static DoctorListOutput from(Doctor doctor) {
        return new DoctorListOutput(
                doctor.getId(),
                doctor.getPerson().name(),
                doctor.getPerson().cpf().formatted(),
                doctor.getPerson().phone());
    }
}
