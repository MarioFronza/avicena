package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public class DefaultListNursesUseCase extends ListNursesUseCase {

    private final NurseGateway nurses;

    public DefaultListNursesUseCase(NurseGateway nurses) {
        this.nurses = nurses;
    }

    @Override
    public Pagination<NurseListOutput> execute(SearchQuery query) {
        return nurses.findAll(query).map(NurseListOutput::from);
    }
}
