package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistAPI;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistRequest;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.application.receptionist.create.CreateReceptionistCommand;
import br.udesc.ceavi.progii.avicena.application.receptionist.update.UpdateReceptionistCommand;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.api.PaginationPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.ReceptionistUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.receptionist.presenters.ReceptionistApiPresenter;

public class ReceptionistController implements ReceptionistAPI {

    private final ReceptionistUseCaseConfig useCases;

    public ReceptionistController(ReceptionistUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(ReceptionistRequest request) {
        return handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            Employment employment = new Employment(
                    input.integer("workHours", request.workHours()),
                    input.decimal("salary", request.salary()),
                    input.integer("overtimeHours", request.overtimeHours()),
                    FormInput.text(request.laborCardNumber()));
            input.throwIfError("Could not create the receptionist");
            return useCases.create()
                    .execute(new CreateReceptionistCommand(person, employment))
                    .id()
                    .toString();
        });
    }

    @Override
    public void update(String id, ReceptionistRequest request) {
        handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            Employment employment = new Employment(
                    input.integer("workHours", request.workHours()),
                    input.decimal("salary", request.salary()),
                    input.integer("overtimeHours", request.overtimeHours()),
                    FormInput.text(request.laborCardNumber()));
            input.throwIfError("Could not update the receptionist");
            useCases.update().execute(new UpdateReceptionistCommand(ReceptionistID.from(id), person, employment));
        });
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(ReceptionistID.from(id)));
    }

    @Override
    public ReceptionistResponse get(String id) {
        return handle(() -> ReceptionistApiPresenter.present(useCases.get().execute(ReceptionistID.from(id))));
    }

    @Override
    public Page<PersonSummary> list(int page, int perPage, String terms) {
        return handle(() -> PaginationPresenter.present(
                useCases.list().execute(new SearchQuery(page, perPage, terms)), ReceptionistApiPresenter::present));
    }
}
