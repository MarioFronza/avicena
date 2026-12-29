package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReceptionistGateway {

    Receptionist create(Receptionist receptionist);

    Receptionist update(Receptionist receptionist);

    void deleteById(ReceptionistID id);

    Optional<Receptionist> findById(ReceptionistID id);

    Optional<Receptionist> findByCpf(Cpf cpf);

    List<Receptionist> findAllById(Collection<ReceptionistID> ids);

    Pagination<Receptionist> findAll(SearchQuery query);
}
