package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs.Option;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public record Directories(List<Option> patients, List<Option> doctors, List<Option> nurses) {

    private static final int PAGE_SIZE = 200;

    public Directories {
        patients = List.copyOf(patients);
        doctors = List.copyOf(doctors);
        nurses = List.copyOf(nurses);
    }

    public static Directories load(AvicenaApi api) {
        return new Directories(options(api.patients()), options(api.doctors()), options(api.nurses()));
    }

    private static List<Option> options(PeopleAPI<?, ?> people) {
        Page<PersonSummary> first = people.list(0, PAGE_SIZE, "");
        return Stream.concat(
                        Stream.of(first),
                        IntStream.range(1, first.pages()).mapToObj(index -> people.list(index, PAGE_SIZE, "")))
                .flatMap(page -> page.items().stream())
                .map(person -> new Option(person.id(), person.name() + " · " + person.cpf()))
                .toList();
    }
}
