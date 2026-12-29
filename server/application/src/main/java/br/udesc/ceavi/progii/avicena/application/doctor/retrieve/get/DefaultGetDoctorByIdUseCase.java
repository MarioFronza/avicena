package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;

public class DefaultGetDoctorByIdUseCase extends GetDoctorByIdUseCase {

    private final DoctorGateway doctors;

    public DefaultGetDoctorByIdUseCase(DoctorGateway doctors) {
        this.doctors = doctors;
    }

    @Override
    public DoctorOutput execute(DoctorID id) {
        return doctors.findById(id).map(DoctorOutput::from).orElseThrow(() -> NotFoundException.with(Doctor.class, id));
    }
}
