package br.udesc.ceavi.progii.avicena.application.nurse.update;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultUpdateNurseUseCase extends UpdateNurseUseCase {

    private final NurseGateway nurses;

    public DefaultUpdateNurseUseCase(NurseGateway nurses) {
        this.nurses = nurses;
    }

    @Override
    public UpdateNurseOutput execute(UpdateNurseCommand command) {
        Nurse nurse = nurses.findById(command.id())
                .orElseThrow(() -> NotFoundException.with(Nurse.class, command.id()))
                .update(command.person(), command.qualification(), command.trainingHours());
        Notification notification = Notification.create();
        nurse.validate(notification);
        UniqueCpf.check(command.person().cpf(), nurses::findByCpf, nurse.getId(), notification);
        notification.throwIfError("Could not update the nurse");
        return UpdateNurseOutput.from(nurses.update(nurse));
    }
}
