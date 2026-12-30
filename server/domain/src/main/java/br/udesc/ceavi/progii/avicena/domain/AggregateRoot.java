package br.udesc.ceavi.progii.avicena.domain;

import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;

public interface AggregateRoot<ID extends Identifier> {

    ID id();

    void validate(ValidationHandler handler);
}
