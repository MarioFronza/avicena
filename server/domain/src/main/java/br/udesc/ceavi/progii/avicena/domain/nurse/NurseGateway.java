package br.udesc.ceavi.progii.avicena.domain.nurse;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NurseGateway {

    Nurse create(Nurse nurse);

    Nurse update(Nurse nurse);

    void deleteById(NurseID id);

    Optional<Nurse> findById(NurseID id);

    Optional<Nurse> findByCpf(Cpf cpf);

    List<Nurse> findAllById(Collection<NurseID> ids);

    Pagination<Nurse> findAll(SearchQuery query);
}
