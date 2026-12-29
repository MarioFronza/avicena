package br.udesc.ceavi.progii.avicena.application.doctor.delete;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;

public class DefaultDeleteDoctorUseCase extends DeleteDoctorUseCase {

    private final DoctorGateway doctors;
    private final AppointmentGateway appointments;

    public DefaultDeleteDoctorUseCase(DoctorGateway doctors, AppointmentGateway appointments) {
        this.doctors = doctors;
        this.appointments = appointments;
    }

    @Override
    public void execute(DoctorID id) {
        if (appointments.existsByDoctor(id))
            throw DomainException.with("The doctor has appointments and cannot be deleted");
        doctors.deleteById(id);
    }
}
