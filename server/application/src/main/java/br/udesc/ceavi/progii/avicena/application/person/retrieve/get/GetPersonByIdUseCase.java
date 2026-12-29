package br.udesc.ceavi.progii.avicena.application.person.retrieve.get;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public interface GetPersonByIdUseCase<T extends PersonRole<ID>, ID extends Identifier> extends UseCase<ID, T> {}
