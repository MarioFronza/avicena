package br.udesc.ceavi.progii.avicena.application.receptionist.delete;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import org.junit.jupiter.api.Test;

class DeleteReceptionistUseCaseTest {

    private final InMemoryReceptionistGateway receptionists = new InMemoryReceptionistGateway();
    private final DeleteReceptionistUseCase useCase = new DefaultDeleteReceptionistUseCase(receptionists);

    @Test
    void deleteRemovesTheReceptionist() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());

        useCase.execute(receptionist.getId());

        assertTrue(receptionists.findById(receptionist.getId()).isEmpty());
    }
}
