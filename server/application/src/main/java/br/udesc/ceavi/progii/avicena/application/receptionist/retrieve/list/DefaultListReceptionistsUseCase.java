package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;

public class DefaultListReceptionistsUseCase extends ListReceptionistsUseCase {

    private final ReceptionistGateway receptionists;

    public DefaultListReceptionistsUseCase(ReceptionistGateway receptionists) {
        this.receptionists = receptionists;
    }

    @Override
    public Pagination<ReceptionistListOutput> execute(SearchQuery query) {
        return receptionists.findAll(query).map(ReceptionistListOutput::from);
    }
}
