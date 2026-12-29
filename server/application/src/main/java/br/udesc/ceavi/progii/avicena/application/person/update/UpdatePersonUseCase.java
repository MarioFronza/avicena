package br.udesc.ceavi.progii.avicena.application.person.update;

import br.udesc.ceavi.progii.avicena.application.UnitUseCase;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public interface UpdatePersonUseCase<T extends PersonRole<ID>, ID extends Identifier> extends UnitUseCase<T> {}
