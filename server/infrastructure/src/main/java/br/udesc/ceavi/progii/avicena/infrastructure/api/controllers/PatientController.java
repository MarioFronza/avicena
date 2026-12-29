package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.patient.PatientAPI;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.patient.create.CreatePatientCommand;
import br.udesc.ceavi.progii.avicena.application.patient.update.UpdatePatientCommand;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.api.PaginationPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases.PatientUseCaseConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.patient.presenters.PatientApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public class PatientController implements PatientAPI {

    private final PatientUseCaseConfig useCases;

    public PatientController(PatientUseCaseConfig useCases) {
        this.useCases = useCases;
    }

    @Override
    public String create(PatientRequest request) {
        return handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            input.throwIfError("Could not create the patient");
            return useCases.create()
                    .execute(new CreatePatientCommand(person))
                    .id()
                    .toString();
        });
    }

    @Override
    public void update(String id, PatientRequest request) {
        handle(() -> {
            FormInput input = new FormInput();
            Person person = PersonApiPresenter.toPerson(request.person(), input);
            input.throwIfError("Could not update the patient");
            useCases.update().execute(new UpdatePatientCommand(PatientID.from(id), person));
        });
    }

    @Override
    public void delete(String id) {
        handle(() -> useCases.delete().execute(PatientID.from(id)));
    }

    @Override
    public PatientResponse get(String id) {
        return handle(() -> PatientApiPresenter.present(useCases.get().execute(PatientID.from(id))));
    }

    @Override
    public Page<PersonSummary> list(int page, int perPage, String terms) {
        return handle(() -> PaginationPresenter.present(
                useCases.list().execute(new SearchQuery(page, perPage, terms)), PatientApiPresenter::present));
    }
}
