package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.person.create.CreatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.create.DefaultCreatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.delete.DefaultDeletePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.delete.DeletePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.get.DefaultGetPersonByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.get.GetPersonByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.list.DefaultListPeopleUseCase;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.list.ListPeopleUseCase;
import br.udesc.ceavi.progii.avicena.application.person.update.DefaultUpdatePersonUseCase;
import br.udesc.ceavi.progii.avicena.application.person.update.UpdatePersonUseCase;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import java.util.function.Predicate;

public record PeopleUseCaseConfig<T extends PersonRole<ID>, ID extends Identifier>(
        CreatePersonUseCase<T, ID> create,
        UpdatePersonUseCase<T, ID> update,
        DeletePersonUseCase<ID> delete,
        GetPersonByIdUseCase<T, ID> get,
        ListPeopleUseCase list) {

    public static <T extends PersonRole<ID>, ID extends Identifier> PeopleUseCaseConfig<T, ID> of(
            Class<T> type, PeopleGateway<T, ID> gateway, Predicate<ID> hasAppointments) {
        return new PeopleUseCaseConfig<>(
                new DefaultCreatePersonUseCase<>(type, gateway),
                new DefaultUpdatePersonUseCase<>(type, gateway),
                new DefaultDeletePersonUseCase<>(type, gateway, hasAppointments),
                new DefaultGetPersonByIdUseCase<>(type, gateway),
                new DefaultListPeopleUseCase(gateway));
    }
}
