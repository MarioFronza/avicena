package br.udesc.ceavi.progii.avicena.application.person.create;

import br.udesc.ceavi.progii.avicena.application.person.Registration;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public final class DefaultCreatePersonUseCase<T extends PersonRole<ID>, ID extends Identifier>
        implements CreatePersonUseCase<T, ID> {

    private final Class<T> type;
    private final PeopleGateway<T, ID> gateway;

    public DefaultCreatePersonUseCase(Class<T> type, PeopleGateway<T, ID> gateway) {
        this.type = type;
        this.gateway = gateway;
    }

    @Override
    public ID execute(T person) {
        String failure = "Could not create the " + Registration.noun(type);
        return gateway.create(Registration.check(person, gateway, failure)).id();
    }
}
