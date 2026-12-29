package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.Identifier;

public interface PersonRole<ID extends Identifier> extends AggregateRoot<ID> {

    Person person();
}
