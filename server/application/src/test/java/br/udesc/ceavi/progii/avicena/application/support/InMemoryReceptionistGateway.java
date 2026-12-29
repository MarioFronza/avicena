package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import java.util.Optional;

public class InMemoryReceptionistGateway extends InMemoryGateway<Receptionist, ReceptionistID>
        implements ReceptionistGateway {

    public InMemoryReceptionistGateway() {
        super(row -> Receptionist.with(row.getId(), row.getPerson(), row.getEmployment()));
    }

    @Override
    public Optional<Receptionist> findByCpf(Cpf cpf) {
        return first(row -> row.getPerson().cpf().equals(cpf));
    }

    @Override
    public Pagination<Receptionist> findAll(SearchQuery query) {
        return page(query, row -> row.getPerson().name());
    }
}
