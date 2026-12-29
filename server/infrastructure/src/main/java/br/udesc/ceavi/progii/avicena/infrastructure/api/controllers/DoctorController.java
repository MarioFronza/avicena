package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorAPI;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.doctor.create.CreateDoctorCommand;
import br.udesc.ceavi.progii.avicena.application.doctor.update.UpdateDoctorCommand;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.api.PaginationPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.DoctorUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.doctor.presenters.DoctorApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public class DoctorController implements DoctorAPI {

    private final DoctorUseCaseConfig useCases;

    public DoctorController(DoctorUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(DoctorRequest request) {
        return handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            input.throwIfError("Could not create the doctor");
            return useCases.create()
                    .execute(new CreateDoctorCommand(
                            person, FormInput.text(request.crm()), FormInput.text(request.specialty())))
                    .id()
                    .toString();
        });
    }

    @Override
    public void update(String id, DoctorRequest request) {
        handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            input.throwIfError("Could not update the doctor");
            useCases.update()
                    .execute(new UpdateDoctorCommand(
                            DoctorID.from(id),
                            person,
                            FormInput.text(request.crm()),
                            FormInput.text(request.specialty())));
        });
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(DoctorID.from(id)));
    }

    @Override
    public DoctorResponse get(String id) {
        return handle(() -> DoctorApiPresenter.present(useCases.get().execute(DoctorID.from(id))));
    }

    @Override
    public Page<PersonSummary> list(int page, int perPage, String terms) {
        return handle(() -> PaginationPresenter.present(
                useCases.list().execute(new SearchQuery(page, perPage, terms)), DoctorApiPresenter::present));
    }
}
