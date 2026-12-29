package br.udesc.ceavi.progii.avicena.application.nurse.delete;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;

public class DefaultDeleteNurseUseCase extends DeleteNurseUseCase {

    private final NurseGateway nurses;
    private final AppointmentGateway appointments;

    public DefaultDeleteNurseUseCase(NurseGateway nurses, AppointmentGateway appointments) {
        this.nurses = nurses;
        this.appointments = appointments;
    }

    @Override
    public void execute(NurseID id) {
        if (appointments.existsByNurse(id))
            throw DomainException.with("The nurse has appointments and cannot be deleted");
        nurses.deleteById(id);
    }
}
