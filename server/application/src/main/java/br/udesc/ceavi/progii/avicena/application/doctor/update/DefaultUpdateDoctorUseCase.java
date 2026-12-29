package br.udesc.ceavi.progii.avicena.application.doctor.update;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultUpdateDoctorUseCase extends UpdateDoctorUseCase {

    private final DoctorGateway doctors;

    public DefaultUpdateDoctorUseCase(DoctorGateway doctors) {
        this.doctors = doctors;
    }

    @Override
    public UpdateDoctorOutput execute(UpdateDoctorCommand command) {
        Doctor doctor = doctors.findById(command.id())
                .orElseThrow(() -> NotFoundException.with(Doctor.class, command.id()))
                .update(command.person(), command.crm(), command.specialty());
        Notification notification = Notification.create();
        doctor.validate(notification);
        UniqueCpf.check(command.person().cpf(), doctors::findByCpf, doctor.getId(), notification);
        notification.throwIfError("Could not update the doctor");
        return UpdateDoctorOutput.from(doctors.update(doctor));
    }
}
