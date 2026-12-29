package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Optional;

public class InMemoryNurseGateway extends InMemoryGateway<Nurse, NurseID> implements NurseGateway {

    public InMemoryNurseGateway() {
        super(row -> Nurse.with(row.getId(), row.getPerson(), row.getQualification(), row.getTrainingHours()));
    }

    @Override
    public Optional<Nurse> findByCpf(Cpf cpf) {
        return first(row -> row.getPerson().cpf().equals(cpf));
    }

    @Override
    public Pagination<Nurse> findAll(SearchQuery query) {
        return page(query, row -> row.getPerson().name());
    }
}
