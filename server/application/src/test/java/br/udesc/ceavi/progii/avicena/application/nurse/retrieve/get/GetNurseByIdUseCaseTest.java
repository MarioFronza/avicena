package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.get;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryNurseGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import org.junit.jupiter.api.Test;

class GetNurseByIdUseCaseTest {

    private final InMemoryNurseGateway nurses = new InMemoryNurseGateway();
    private final GetNurseByIdUseCase useCase = new DefaultGetNurseByIdUseCase(nurses);

    @Test
    void getReturnsTheStoredNurse() {
        Nurse nurse = nurses.create(Fixtures.nurse());

        assertEquals(NurseOutput.from(nurse), useCase.execute(nurse.getId()));
    }

    @Test
    void getFailsForAMissingNurse() {
        NurseID id = NurseID.unique();

        NotFoundException exception = assertThrows(NotFoundException.class, () -> useCase.execute(id));

        assertEquals("Nurse with ID " + id + " was not found", exception.getMessage());
    }
}
