package br.udesc.ceavi.progii.avicena.application.patient.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public abstract class ListPatientsUseCase extends UseCase<SearchQuery, Pagination<PatientListOutput>> {}
