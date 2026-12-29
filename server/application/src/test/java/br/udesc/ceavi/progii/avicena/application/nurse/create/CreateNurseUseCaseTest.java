package br.udesc.ceavi.progii.avicena.application.nurse.create;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryNurseGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateNurseUseCaseTest {

    private final InMemoryNurseGateway nurses = new InMemoryNurseGateway();
    private final CreateNurseUseCase useCase = new DefaultCreateNurseUseCase(nurses);

    @Test
    void createStoresAValidNurse() {
        Person person = Fixtures.person("Ana");

        CreateNurseOutput output = useCase.execute(new CreateNurseCommand(person, "Technician", 100));

        assertEquals(person, nurses.findById(output.id()).orElseThrow().getPerson());
    }

    @Test
    void createRejectsInvalidDataWithEveryError() {
        Person person = new Person("", Cpf.of("1"), "", null, MaritalStatus.SINGLE);

        NotificationException exception = assertThrows(
                NotificationException.class, () -> useCase.execute(new CreateNurseCommand(person, "Technician", 100)));

        assertEquals("Could not create the nurse", exception.getMessage());
        assertEquals(3, exception.getErrors().size());
        assertEquals(0, nurses.all().size());
    }

    @Test
    void createRejectsACpfAlreadyRegistered() {
        Person person = Fixtures.person("Ana");
        useCase.execute(new CreateNurseCommand(person, "Technician", 100));

        NotificationException exception = assertThrows(
                NotificationException.class, () -> useCase.execute(new CreateNurseCommand(person, "Technician", 100)));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }
}
