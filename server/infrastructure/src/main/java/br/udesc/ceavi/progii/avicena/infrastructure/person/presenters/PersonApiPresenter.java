package br.udesc.ceavi.progii.avicena.infrastructure.person.presenters;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.Values.convert;
import static br.udesc.ceavi.progii.avicena.infrastructure.api.Values.text;

import br.udesc.ceavi.progii.avicena.api.person.AddressData;
import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.person.retrieve.list.PersonListOutput;
import br.udesc.ceavi.progii.avicena.domain.person.Address;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public final class PersonApiPresenter {

    private PersonApiPresenter() {}

    public static Person toPerson(PersonData data, FormInput input) {
        return new Person(
                FormInput.text(data.name()),
                Cpf.of(data.cpf()),
                FormInput.text(data.phone()),
                Optional.ofNullable(data.address())
                        .filter(PersonApiPresenter::filled)
                        .map(address -> toAddress(address, input))
                        .orElse(null),
                convert(data.maritalStatus(), MaritalStatus.class));
    }

    public static PersonData present(Person person) {
        return new PersonData(
                person.name(),
                person.cpf().formatted(),
                person.phone(),
                convert(person.maritalStatus(), br.udesc.ceavi.progii.avicena.api.person.MaritalStatus.class),
                Optional.ofNullable(person.address())
                        .map(PersonApiPresenter::present)
                        .orElse(null));
    }

    public static PersonSummary summary(PersonListOutput output) {
        return new PersonSummary(output.id().value().toString(), output.name(), output.cpf(), output.phone());
    }

    private static boolean filled(AddressData data) {
        return Stream.of(
                        data.street(),
                        data.number(),
                        data.complement(),
                        data.neighborhood(),
                        data.city(),
                        data.zipCode())
                .map(FormInput::text)
                .anyMatch(Objects::nonNull);
    }

    private static Address toAddress(AddressData data, FormInput input) {
        return new Address(
                FormInput.text(data.street()),
                input.integer("number", data.number()),
                FormInput.text(data.complement()),
                FormInput.text(data.neighborhood()),
                FormInput.text(data.city()),
                FormInput.text(data.zipCode()));
    }

    private static AddressData present(Address address) {
        return new AddressData(
                address.street(),
                text(address.number()),
                address.complement(),
                address.neighborhood(),
                address.city(),
                address.zipCode());
    }
}
