package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Optional;

public class InMemoryDoctorGateway extends InMemoryGateway<Doctor, DoctorID> implements DoctorGateway {

    public InMemoryDoctorGateway() {
        super(row -> Doctor.with(row.getId(), row.getPerson(), row.getCrm(), row.getSpecialty()));
    }

    @Override
    public Optional<Doctor> findByCpf(Cpf cpf) {
        return first(row -> row.getPerson().cpf().equals(cpf));
    }

    @Override
    public Pagination<Doctor> findAll(SearchQuery query) {
        return page(query, row -> row.getPerson().name());
    }
}
