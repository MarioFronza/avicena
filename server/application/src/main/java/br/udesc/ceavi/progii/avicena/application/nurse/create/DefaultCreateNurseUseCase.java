package br.udesc.ceavi.progii.avicena.application.nurse.create;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreateNurseUseCase extends CreateNurseUseCase {

    private final NurseGateway nurses;

    public DefaultCreateNurseUseCase(NurseGateway nurses) {
        this.nurses = nurses;
    }

    @Override
    public CreateNurseOutput execute(CreateNurseCommand command) {
        Nurse nurse = Nurse.newNurse(command.person(), command.qualification(), command.trainingHours());
        Notification notification = Notification.create();
        nurse.validate(notification);
        UniqueCpf.check(command.person().cpf(), nurses::findByCpf, nurse.getId(), notification);
        notification.throwIfError("Could not create the nurse");
        return CreateNurseOutput.from(nurses.create(nurse));
    }
}
