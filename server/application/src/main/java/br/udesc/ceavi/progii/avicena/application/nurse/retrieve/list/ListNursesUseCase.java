package br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public abstract class ListNursesUseCase extends UseCase<SearchQuery, Pagination<NurseListOutput>> {}
