package br.udesc.ceavi.progii.avicena.application.person.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;

public record PersonListOutput(Identifier id, String name, String cpf, String phone) {

    public static PersonListOutput from(PersonRole<?> role) {
        return new PersonListOutput(
                role.id(),
                role.person().name(),
                role.person().cpf().formatted(),
                role.person().phone());
    }
}
