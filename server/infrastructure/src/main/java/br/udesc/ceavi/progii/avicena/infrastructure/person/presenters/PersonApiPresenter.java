package br.udesc.ceavi.progii.avicena.infrastructure.person.presenters;

import br.udesc.ceavi.progii.avicena.api.person.AddressData;
import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.domain.person.Address;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import java.util.Objects;
import java.util.stream.Stream;

public final class PersonApiPresenter {

    private PersonApiPresenter() {}

    public static Person toPerson(PersonData data, FormInput input) {
        return new Person(
                FormInput.text(data.name()),
                Cpf.of(data.cpf()),
                FormInput.text(data.phone()),
                toAddress(data.address(), input),
                data.maritalStatus() == null
                        ? null
                        : MaritalStatus.valueOf(data.maritalStatus().name()));
    }

    public static PersonData present(Person person) {
        return new PersonData(
                person.name(),
                person.cpf().formatted(),
                person.phone(),
                person.maritalStatus() == null
                        ? null
                        : br.udesc.ceavi.progii.avicena.api.person.MaritalStatus.valueOf(
                                person.maritalStatus().name()),
                present(person.address()));
    }

    private static Address toAddress(AddressData data, FormInput input) {
        if (data == null) return null;
        boolean empty = Stream.of(
                        data.street(),
                        data.number(),
                        data.complement(),
                        data.neighborhood(),
                        data.city(),
                        data.zipCode())
                .map(FormInput::text)
                .allMatch(Objects::isNull);
        if (empty) return null;
        return new Address(
                FormInput.text(data.street()),
                input.integer("number", data.number()),
                FormInput.text(data.complement()),
                FormInput.text(data.neighborhood()),
                FormInput.text(data.city()),
                FormInput.text(data.zipCode()));
    }

    private static AddressData present(Address address) {
        if (address == null) return null;
        return new AddressData(
                address.street(),
                address.number() == null ? null : address.number().toString(),
                address.complement(),
                address.neighborhood(),
                address.city(),
                address.zipCode());
    }
}
