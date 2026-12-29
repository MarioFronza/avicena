package br.udesc.ceavi.progii.avicena.application.receptionist.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpdateReceptionistUseCaseTest {

    private final InMemoryReceptionistGateway receptionists = new InMemoryReceptionistGateway();
    private final UpdateReceptionistUseCase useCase = new DefaultUpdateReceptionistUseCase(receptionists);

    @Test
    void updateReplacesTheDataAndKeepsTheIdentity() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());
        Person person = new Person(
                "Renamed",
                receptionist.getPerson().cpf(),
                "1234",
                null,
                receptionist.getPerson().maritalStatus());

        useCase.execute(new UpdateReceptionistCommand(receptionist.getId(), person, receptionist.getEmployment()));

        assertEquals(
                person,
                receptionists.findById(receptionist.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateRejectsTheCpfOfAnotherReceptionist() {
        Receptionist receptionist = receptionists.create(Fixtures.receptionist());
        Receptionist other = receptionists.create(Fixtures.receptionist());
        Person person = Fixtures.person("Ana");
        Person stolen =
                new Person(person.name(), other.getPerson().cpf(), person.phone(), null, person.maritalStatus());

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(
                        new UpdateReceptionistCommand(receptionist.getId(), stolen, receptionist.getEmployment())));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void updateFailsForAMissingReceptionist() {
        Receptionist receptionist = Fixtures.receptionist();

        assertThrows(
                NotFoundException.class,
                () -> useCase.execute(new UpdateReceptionistCommand(
                        ReceptionistID.unique(), receptionist.getPerson(), receptionist.getEmployment())));
    }
}
