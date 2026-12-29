package br.udesc.ceavi.progii.avicena.application.user.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public abstract class ListUsersUseCase extends UseCase<SearchQuery, Pagination<UserListOutput>> {}
