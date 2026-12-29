package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Optional;

public class InMemoryPatientGateway extends InMemoryGateway<Patient, PatientID> implements PatientGateway {

    public InMemoryPatientGateway() {
        super(row -> Patient.with(row.getId(), row.getPerson()));
    }

    @Override
    public Optional<Patient> findByCpf(Cpf cpf) {
        return first(row -> row.getPerson().cpf().equals(cpf));
    }

    @Override
    public Pagination<Patient> findAll(SearchQuery query) {
        return page(query, row -> row.getPerson().name());
    }
}
