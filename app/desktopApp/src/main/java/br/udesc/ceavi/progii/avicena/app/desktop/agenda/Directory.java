package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs.Option;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Directory {

    private static final int PAGE_SIZE = 200;

    private Directory() {}

    public static List<Option> of(PeopleAPI<?, ?> people) {
        Page<PersonSummary> first = people.list(0, PAGE_SIZE, "");
        return Stream.concat(
                        Stream.of(first),
                        IntStream.range(1, first.pages()).mapToObj(index -> people.list(index, PAGE_SIZE, "")))
                .flatMap(page -> page.items().stream())
                .map(person -> new Option(person.id(), person.name() + " · " + person.cpf()))
                .toList();
    }
}
