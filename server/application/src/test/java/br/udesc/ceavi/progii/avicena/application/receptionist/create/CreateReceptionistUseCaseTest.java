package br.udesc.ceavi.progii.avicena.application.receptionist.create;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateReceptionistUseCaseTest {

    private final InMemoryReceptionistGateway receptionists = new InMemoryReceptionistGateway();
    private final CreateReceptionistUseCase useCase = new DefaultCreateReceptionistUseCase(receptionists);

    @Test
    void createStoresAValidReceptionist() {
        Person person = Fixtures.person("Ana");

        CreateReceptionistOutput output = useCase.execute(new CreateReceptionistCommand(person, Fixtures.employment()));

        assertEquals(person, receptionists.findById(output.id()).orElseThrow().getPerson());
    }

    @Test
    void createRejectsInvalidDataWithEveryError() {
        Person person = new Person("", Cpf.of("1"), "", null, MaritalStatus.SINGLE);

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(new CreateReceptionistCommand(person, Fixtures.employment())));

        assertEquals("Could not create the receptionist", exception.getMessage());
        assertEquals(3, exception.getErrors().size());
        assertEquals(0, receptionists.all().size());
    }

    @Test
    void createRejectsACpfAlreadyRegistered() {
        Person person = Fixtures.person("Ana");
        useCase.execute(new CreateReceptionistCommand(person, Fixtures.employment()));

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(new CreateReceptionistCommand(person, Fixtures.employment())));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }
}
