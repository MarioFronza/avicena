package br.udesc.ceavi.progii.avicena.application.person.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public final class DefaultGetPersonByIdUseCase<T extends PersonRole<ID>, ID extends Identifier>
        implements GetPersonByIdUseCase<T, ID> {

    private final Class<T> type;
    private final PeopleGateway<T, ID> gateway;

    public DefaultGetPersonByIdUseCase(Class<T> type, PeopleGateway<T, ID> gateway) {
        this.type = type;
        this.gateway = gateway;
    }

    @Override
    public T execute(ID id) {
        return gateway.findById(id).orElseThrow(() -> NotFoundException.with(type, id));
    }
}
