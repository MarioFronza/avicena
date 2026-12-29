package br.udesc.ceavi.progii.avicena.application.doctor.create;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreateDoctorUseCase extends CreateDoctorUseCase {

    private final DoctorGateway doctors;

    public DefaultCreateDoctorUseCase(DoctorGateway doctors) {
        this.doctors = doctors;
    }

    @Override
    public CreateDoctorOutput execute(CreateDoctorCommand command) {
        Doctor doctor = Doctor.newDoctor(command.person(), command.crm(), command.specialty());
        Notification notification = Notification.create();
        doctor.validate(notification);
        UniqueCpf.check(command.person().cpf(), doctors::findByCpf, doctor.getId(), notification);
        notification.throwIfError("Could not create the doctor");
        return CreateDoctorOutput.from(doctors.create(doctor));
    }
}
