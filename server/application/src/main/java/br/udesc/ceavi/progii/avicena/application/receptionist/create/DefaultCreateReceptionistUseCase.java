package br.udesc.ceavi.progii.avicena.application.receptionist.create;

import br.udesc.ceavi.progii.avicena.application.shared.UniqueCpf;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;

public class DefaultCreateReceptionistUseCase extends CreateReceptionistUseCase {

    private final ReceptionistGateway receptionists;

    public DefaultCreateReceptionistUseCase(ReceptionistGateway receptionists) {
        this.receptionists = receptionists;
    }

    @Override
    public CreateReceptionistOutput execute(CreateReceptionistCommand command) {
        Receptionist receptionist = Receptionist.newReceptionist(command.person(), command.employment());
        Notification notification = Notification.create();
        receptionist.validate(notification);
        UniqueCpf.check(command.person().cpf(), receptionists::findByCpf, receptionist.getId(), notification);
        notification.throwIfError("Could not create the receptionist");
        return CreateReceptionistOutput.from(receptionists.create(receptionist));
    }
}
