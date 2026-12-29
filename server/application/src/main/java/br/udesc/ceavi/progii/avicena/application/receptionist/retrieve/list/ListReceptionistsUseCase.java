package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public abstract class ListReceptionistsUseCase extends UseCase<SearchQuery, Pagination<ReceptionistListOutput>> {}
