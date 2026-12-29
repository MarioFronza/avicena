package br.udesc.ceavi.progii.avicena.application.doctor.create;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryDoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateDoctorUseCaseTest {

    private final InMemoryDoctorGateway doctors = new InMemoryDoctorGateway();
    private final CreateDoctorUseCase useCase = new DefaultCreateDoctorUseCase(doctors);

    @Test
    void createStoresAValidDoctor() {
        Person person = Fixtures.person("Ana");

        CreateDoctorOutput output = useCase.execute(new CreateDoctorCommand(person, "CRM-1", "Cardiology"));

        assertEquals(person, doctors.findById(output.id()).orElseThrow().getPerson());
    }

    @Test
    void createRejectsInvalidDataWithEveryError() {
        Person person = new Person("", Cpf.of("1"), "", null, MaritalStatus.SINGLE);

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(new CreateDoctorCommand(person, "CRM-1", "Cardiology")));

        assertEquals("Could not create the doctor", exception.getMessage());
        assertEquals(3, exception.getErrors().size());
        assertEquals(0, doctors.all().size());
    }

    @Test
    void createRejectsACpfAlreadyRegistered() {
        Person person = Fixtures.person("Ana");
        useCase.execute(new CreateDoctorCommand(person, "CRM-1", "Cardiology"));

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(new CreateDoctorCommand(person, "CRM-1", "Cardiology")));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }
}
