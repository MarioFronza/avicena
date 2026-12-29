package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.receptionist.create.CreateReceptionistUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.create.DefaultCreateReceptionistUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.delete.DefaultDeleteReceptionistUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.delete.DeleteReceptionistUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.get.DefaultGetReceptionistByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.get.GetReceptionistByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list.DefaultListReceptionistsUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list.ListReceptionistsUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.update.DefaultUpdateReceptionistUseCase;
import br.udesc.ceavi.progii.avicena.application.receptionist.update.UpdateReceptionistUseCase;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;

public record ReceptionistUseCaseConfig(
        CreateReceptionistUseCase create,
        UpdateReceptionistUseCase update,
        DeleteReceptionistUseCase delete,
        GetReceptionistByIdUseCase get,
        ListReceptionistsUseCase list) {

    public static ReceptionistUseCaseConfig of(ReceptionistGateway receptionists) {
        return new ReceptionistUseCaseConfig(
                new DefaultCreateReceptionistUseCase(receptionists),
                new DefaultUpdateReceptionistUseCase(receptionists),
                new DefaultDeleteReceptionistUseCase(receptionists),
                new DefaultGetReceptionistByIdUseCase(receptionists),
                new DefaultListReceptionistsUseCase(receptionists));
    }
}
