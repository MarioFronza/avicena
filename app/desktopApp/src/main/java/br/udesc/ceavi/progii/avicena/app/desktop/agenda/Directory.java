package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs.Option;
import java.util.ArrayList;
import java.util.List;

public final class Directory {

    private static final int PAGE_SIZE = 200;

    private Directory() {}

    public static List<Option> of(PeopleAPI<?, ?> people) {
        List<Option> options = new ArrayList<>();
        Page<PersonSummary> page;
        int index = 0;
        do {
            page = people.list(index++, PAGE_SIZE, "");
            page.items().forEach(person -> options.add(new Option(person.id(), person.name() + " · " + person.cpf())));
        } while (index < page.pages());
        return options;
    }
}
