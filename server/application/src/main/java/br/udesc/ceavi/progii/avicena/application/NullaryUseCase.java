package br.udesc.ceavi.progii.avicena.application;

@FunctionalInterface
public interface NullaryUseCase<OUT> {

    OUT execute();
}
