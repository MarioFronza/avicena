package br.udesc.ceavi.progii.avicena.application.person.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;

public final class DefaultListPeopleUseCase implements ListPeopleUseCase {

    private final PeopleGateway<?, ?> gateway;

    public DefaultListPeopleUseCase(PeopleGateway<?, ?> gateway) {
        this.gateway = gateway;
    }

    @Override
    public Pagination<PersonListOutput> execute(SearchQuery query) {
        return gateway.findAll(query).map(PersonListOutput::from);
    }
}
