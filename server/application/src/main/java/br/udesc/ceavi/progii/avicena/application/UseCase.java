package br.udesc.ceavi.progii.avicena.application;

public abstract class UseCase<IN, OUT> {

    public abstract OUT execute(IN input);
}
