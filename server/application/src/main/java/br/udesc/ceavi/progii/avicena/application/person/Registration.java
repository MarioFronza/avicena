package br.udesc.ceavi.progii.avicena.application.person;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.util.Optional;

public final class Registration {

    private Registration() {}

    public static <T extends PersonRole<ID>, ID extends Identifier> T check(
            T person, PeopleGateway<T, ID> gateway, String failure) {
        Notification notification = Notification.create();
        person.validate(notification);
        Optional.ofNullable(person.person().cpf())
                .filter(Cpf::isValid)
                .flatMap(gateway::findByCpf)
                .filter(found -> !found.id().equals(person.id()))
                .ifPresent(found -> notification.append(new Error("cpf", "is already registered")));
        notification.throwIfError(failure);
        return person;
    }

    public static String noun(Class<?> type) {
        return type.getSimpleName().toLowerCase();
    }
}
