package br.udesc.ceavi.progii.avicena.application.patient.create;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryPatientGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreatePatientUseCaseTest {

    private final InMemoryPatientGateway patients = new InMemoryPatientGateway();
    private final CreatePatientUseCase useCase = new DefaultCreatePatientUseCase(patients);

    @Test
    void createStoresAValidPatient() {
        Person person = Fixtures.person("Ana");

        CreatePatientOutput output = useCase.execute(new CreatePatientCommand(person));

        assertEquals(person, patients.findById(output.id()).orElseThrow().getPerson());
    }

    @Test
    void createRejectsInvalidDataWithEveryError() {
        Person person = new Person("", Cpf.of("1"), "", null, MaritalStatus.SINGLE);

        NotificationException exception =
                assertThrows(NotificationException.class, () -> useCase.execute(new CreatePatientCommand(person)));

        assertEquals("Could not create the patient", exception.getMessage());
        assertEquals(3, exception.getErrors().size());
        assertEquals(0, patients.all().size());
    }

    @Test
    void createRejectsACpfAlreadyRegistered() {
        Person person = Fixtures.person("Ana");
        useCase.execute(new CreatePatientCommand(person));

        NotificationException exception =
                assertThrows(NotificationException.class, () -> useCase.execute(new CreatePatientCommand(person)));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }
}
