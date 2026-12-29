package br.udesc.ceavi.progii.avicena.application.person.create;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public interface CreatePersonUseCase<T extends PersonRole<ID>, ID extends Identifier> extends UseCase<T, ID> {}
