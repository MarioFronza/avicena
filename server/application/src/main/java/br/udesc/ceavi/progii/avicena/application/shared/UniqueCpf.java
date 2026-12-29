package br.udesc.ceavi.progii.avicena.application.shared;

import br.udesc.ceavi.progii.avicena.domain.Entity;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import java.util.Optional;
import java.util.function.Function;

public final class UniqueCpf {

    private UniqueCpf() {}

    public static <T extends Entity<?>> void check(
            Cpf cpf, Function<Cpf, Optional<T>> findByCpf, Identifier owner, ValidationHandler handler) {
        if (cpf == null || !cpf.isValid()) return;
        findByCpf
                .apply(cpf)
                .filter(found -> !found.getId().equals(owner))
                .ifPresent(found -> handler.append(new Error("cpf", "is already registered")));
    }
}
