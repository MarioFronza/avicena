package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseAPI;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.nurse.create.CreateNurseCommand;
import br.udesc.ceavi.progii.avicena.application.nurse.update.UpdateNurseCommand;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.api.PaginationPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.NurseUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.nurse.presenters.NurseApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public class NurseController implements NurseAPI {

    private final NurseUseCaseConfig useCases;

    public NurseController(NurseUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(NurseRequest request) {
        return handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            Integer trainingHours = input.integer("trainingHours", request.trainingHours());
            input.throwIfError("Could not create the nurse");
            return useCases.create()
                    .execute(new CreateNurseCommand(person, FormInput.text(request.qualification()), trainingHours))
                    .id()
                    .toString();
        });
    }

    @Override
    public void update(String id, NurseRequest request) {
        handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            Integer trainingHours = input.integer("trainingHours", request.trainingHours());
            input.throwIfError("Could not update the nurse");
            useCases.update()
                    .execute(new UpdateNurseCommand(
                            NurseID.from(id), person, FormInput.text(request.qualification()), trainingHours));
        });
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(NurseID.from(id)));
    }

    @Override
    public NurseResponse get(String id) {
        return handle(() -> NurseApiPresenter.present(useCases.get().execute(NurseID.from(id))));
    }

    @Override
    public Page<PersonSummary> list(int page, int perPage, String terms) {
        return handle(() -> PaginationPresenter.present(
                useCases.list().execute(new SearchQuery(page, perPage, terms)), NurseApiPresenter::present));
    }
}
