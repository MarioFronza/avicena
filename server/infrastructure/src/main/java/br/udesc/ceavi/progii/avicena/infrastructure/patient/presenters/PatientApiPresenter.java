package br.udesc.ceavi.progii.avicena.infrastructure.patient.presenters;

import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.patient.retrieve.get.PatientOutput;
import br.udesc.ceavi.progii.avicena.application.patient.retrieve.list.PatientListOutput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public final class PatientApiPresenter {

    private PatientApiPresenter() {}

    public static PatientResponse present(PatientOutput output) {
        return new PatientResponse(output.id().toString(), PersonApiPresenter.present(output.person()));
    }

    public static PersonSummary present(PatientListOutput output) {
        return new PersonSummary(output.id().toString(), output.name(), output.cpf(), output.phone());
    }
}
