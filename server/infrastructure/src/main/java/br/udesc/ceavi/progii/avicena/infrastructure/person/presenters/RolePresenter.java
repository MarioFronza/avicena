package br.udesc.ceavi.progii.avicena.infrastructure.person.presenters;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import java.util.function.Function;
import java.util.function.Supplier;

public record RolePresenter<REQUEST, RESPONSE, T extends PersonRole<ID>, ID extends Identifier>(
        Supplier<ID> unique, Function<String, ID> parse, Reader<REQUEST, T, ID> read, Function<T, RESPONSE> present) {

    @FunctionalInterface
    public interface Reader<REQUEST, T, ID> {

        T read(ID id, REQUEST request, FormInput input);
    }
}
