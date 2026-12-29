package br.udesc.ceavi.progii.avicena.application.person.update;

import br.udesc.ceavi.progii.avicena.application.person.Registration;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public final class DefaultUpdatePersonUseCase<T extends PersonRole<ID>, ID extends Identifier>
        implements UpdatePersonUseCase<T, ID> {

    private final Class<T> type;
    private final PeopleGateway<T, ID> gateway;

    public DefaultUpdatePersonUseCase(Class<T> type, PeopleGateway<T, ID> gateway) {
        this.type = type;
        this.gateway = gateway;
    }

    @Override
    public void execute(T person) {
        gateway.findById(person.id()).orElseThrow(() -> NotFoundException.with(type, person.id()));
        gateway.update(Registration.check(person, gateway, "Could not update the " + Registration.noun(type)));
    }
}
