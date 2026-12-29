package br.udesc.ceavi.progii.avicena.application.nurse.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryNurseGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotificationException;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpdateNurseUseCaseTest {

    private final InMemoryNurseGateway nurses = new InMemoryNurseGateway();
    private final UpdateNurseUseCase useCase = new DefaultUpdateNurseUseCase(nurses);

    @Test
    void updateReplacesTheDataAndKeepsTheIdentity() {
        Nurse nurse = nurses.create(Fixtures.nurse());
        Person person = new Person(
                "Renamed",
                nurse.getPerson().cpf(),
                "1234",
                null,
                nurse.getPerson().maritalStatus());

        useCase.execute(
                new UpdateNurseCommand(nurse.getId(), person, nurse.getQualification(), nurse.getTrainingHours()));

        assertEquals(person, nurses.findById(nurse.getId()).orElseThrow().getPerson());
    }

    @Test
    void updateRejectsTheCpfOfAnotherNurse() {
        Nurse nurse = nurses.create(Fixtures.nurse());
        Nurse other = nurses.create(Fixtures.nurse());
        Person person = Fixtures.person("Ana");
        Person stolen =
                new Person(person.name(), other.getPerson().cpf(), person.phone(), null, person.maritalStatus());

        NotificationException exception = assertThrows(
                NotificationException.class,
                () -> useCase.execute(new UpdateNurseCommand(
                        nurse.getId(), stolen, nurse.getQualification(), nurse.getTrainingHours())));

        assertEquals(List.of(new Error("cpf", "is already registered")), exception.getErrors());
    }

    @Test
    void updateFailsForAMissingNurse() {
        Nurse nurse = Fixtures.nurse();

        assertThrows(
                NotFoundException.class,
                () -> useCase.execute(new UpdateNurseCommand(
                        NurseID.unique(), nurse.getPerson(), nurse.getQualification(), nurse.getTrainingHours())));
    }
}
