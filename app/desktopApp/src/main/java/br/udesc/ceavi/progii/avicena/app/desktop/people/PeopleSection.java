package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import java.util.function.Supplier;

public record PeopleSection<REQUEST, RESPONSE>(
        String heading, String noun, PeopleAPI<REQUEST, RESPONSE> api, Supplier<PersonForm<REQUEST, RESPONSE>> forms) {}
