package br.udesc.ceavi.progii.avicena.application.receptionist.update;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultUpdateReceptionistUseCase extends UpdateReceptionistUseCase {

    private final ReceptionistGateway receptionists;

    public DefaultUpdateReceptionistUseCase(ReceptionistGateway receptionists) {
        this.receptionists = receptionists;
    }

    @Override
    public UpdateReceptionistOutput execute(UpdateReceptionistCommand command) {
        Receptionist receptionist = receptionists
                .findById(command.id())
                .orElseThrow(() -> NotFoundException.with(Receptionist.class, command.id()))
                .update(command.person(), command.employment());
        Notification notification = Notification.create();
        receptionist.validate(notification);
        UniqueCpf.check(command.person().cpf(), receptionists::findByCpf, receptionist.getId(), notification);
        notification.throwIfError("Could not update the receptionist");
        return UpdateReceptionistOutput.from(receptionists.update(receptionist));
    }
}
