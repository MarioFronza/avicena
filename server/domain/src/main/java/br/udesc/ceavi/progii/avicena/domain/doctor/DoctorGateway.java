package br.udesc.ceavi.progii.avicena.domain.doctor;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DoctorGateway {

    Doctor create(Doctor doctor);

    Doctor update(Doctor doctor);

    void deleteById(DoctorID id);

    Optional<Doctor> findById(DoctorID id);

    Optional<Doctor> findByCpf(Cpf cpf);

    List<Doctor> findAllById(Collection<DoctorID> ids);

    Pagination<Doctor> findAll(SearchQuery query);
}
