package br.udesc.ceavi.progii.avicena.application;

@FunctionalInterface
public interface UseCase<IN, OUT> {

    OUT execute(IN input);
}
