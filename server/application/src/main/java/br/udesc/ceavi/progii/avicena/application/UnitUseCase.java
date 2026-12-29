package br.udesc.ceavi.progii.avicena.application;

@FunctionalInterface
public interface UnitUseCase<IN> {

    void execute(IN input);
}
