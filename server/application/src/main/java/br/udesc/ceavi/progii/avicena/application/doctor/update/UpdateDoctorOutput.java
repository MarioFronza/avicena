package br.udesc.ceavi.progii.avicena.application.doctor.update;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;

public record UpdateDoctorOutput(DoctorID id) {

    public static UpdateDoctorOutput from(Doctor doctor) {
        return new UpdateDoctorOutput(doctor.getId());
    }
}
