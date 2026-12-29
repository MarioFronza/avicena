package br.udesc.ceavi.progii.avicena.application.person.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public interface ListPeopleUseCase extends UseCase<SearchQuery, Pagination<PersonListOutput>> {}
