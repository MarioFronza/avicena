package br.udesc.ceavi.progii.avicena.application.person.delete;

import br.udesc.ceavi.progii.avicena.application.person.Registration;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import java.util.function.Predicate;

public final class DefaultDeletePersonUseCase<T extends PersonRole<ID>, ID extends Identifier>
        implements DeletePersonUseCase<ID> {

    private final Class<T> type;
    private final PeopleGateway<T, ID> gateway;
    private final Predicate<ID> hasAppointments;

    public DefaultDeletePersonUseCase(Class<T> type, PeopleGateway<T, ID> gateway, Predicate<ID> hasAppointments) {
        this.type = type;
        this.gateway = gateway;
        this.hasAppointments = hasAppointments;
    }

    @Override
    public void execute(ID id) {
        if (hasAppointments.test(id))
            throw DomainException.with("The " + Registration.noun(type) + " has appointments and cannot be deleted");
        gateway.deleteById(id);
    }
}
