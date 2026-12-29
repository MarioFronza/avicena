package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.get;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import org.junit.jupiter.api.Test;

class GetReceptionistByIdUseCaseTest {

    private final InMemoryReceptionistGateway receptionists = new InMemoryReceptionistGateway();
    private final GetReceptionistByIdUseCase useCase = new DefaultGetReceptionistByIdUseCase(receptionists);

    @Test
    void getReturnsTheStoredReceptionist() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());

        assertEquals(ReceptionistOutput.from(receptionist), useCase.execute(receptionist.getId()));
    }

    @Test
    void getFailsForAMissingReceptionist() {
        ReceptionistID id = ReceptionistID.unique();

        NotFoundException exception = assertThrows(NotFoundException.class, () -> useCase.execute(id));

        assertEquals("Receptionist with ID " + id + " was not found", exception.getMessage());
    }
}
