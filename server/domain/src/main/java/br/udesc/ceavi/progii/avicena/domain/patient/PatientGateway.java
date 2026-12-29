package br.udesc.ceavi.progii.avicena.domain.patient;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PatientGateway {

    Patient create(Patient patient);

    Patient update(Patient patient);

    void deleteById(PatientID id);

    Optional<Patient> findById(PatientID id);

    Optional<Patient> findByCpf(Cpf cpf);

    List<Patient> findAllById(Collection<PatientID> ids);

    Pagination<Patient> findAll(SearchQuery query);
}
