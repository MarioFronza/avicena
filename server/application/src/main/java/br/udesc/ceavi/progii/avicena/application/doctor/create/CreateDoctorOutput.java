package br.udesc.ceavi.progii.avicena.application.doctor.create;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;

public record CreateDoctorOutput(DoctorID id) {

    public static CreateDoctorOutput from(Doctor doctor) {
        return new CreateDoctorOutput(doctor.getId());
    }
}
