package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.api.PaginationPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.PeopleUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.RolePresenter;

public final class PeopleController<REQUEST, RESPONSE, T extends PersonRole<ID>, ID extends Identifier>
        implements PeopleAPI<REQUEST, RESPONSE> {

    private final String noun;
    private final PeopleUseCaseConfig<T, ID> useCases;
    private final RolePresenter<REQUEST, RESPONSE, T, ID> presenter;

    public PeopleController(
            String noun, PeopleUseCaseConfig<T, ID> useCases, RolePresenter<REQUEST, RESPONSE, T, ID> presenter) {
        this.noun = noun;
        this.useCases = useCases;
        this.presenter = presenter;
    }

    @Override
    public String create(REQUEST request) {
        return handle(() -> useCases.create()
                .execute(read(presenter.unique().get(), request, "create"))
                .value()
                .toString());
    }

    @Override
    public void update(String id, REQUEST request) {
        handle(() -> useCases.update().execute(read(presenter.parse().apply(id), request, "update")));
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(presenter.parse().apply(id)));
    }

    @Override
    public RESPONSE get(String id) {
        return handle(() -> presenter
                .present()
                .apply(useCases.get().execute(presenter.parse().apply(id))));
    }

    @Override
    public Page<PersonSummary> list(int page, int perPage, String terms) {
        return handle(() -> PaginationPresenter.present(
                useCases.list().execute(new SearchQuery(page, perPage, terms)), PersonApiPresenter::summary));
    }

    private T read(ID id, REQUEST request, String verb) {
        FormInput input = new FormInput();
        T person = presenter.read().read(id, request, input);
        input.throwIfError("Could not " + verb + " the " + noun);
        return person;
    }
}
