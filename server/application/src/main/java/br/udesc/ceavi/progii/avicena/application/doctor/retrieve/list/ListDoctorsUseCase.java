package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public abstract class ListDoctorsUseCase extends UseCase<SearchQuery, Pagination<DoctorListOutput>> {}
