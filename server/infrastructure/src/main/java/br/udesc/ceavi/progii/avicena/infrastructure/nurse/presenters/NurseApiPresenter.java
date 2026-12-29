package br.udesc.ceavi.progii.avicena.infrastructure.nurse.presenters;

import br.udesc.ceavi.progii.avicena.api.nurse.NurseResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.nurse.retrieve.get.NurseOutput;
import br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list.NurseListOutput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public final class NurseApiPresenter {

    private NurseApiPresenter() {}

    public static NurseResponse present(NurseOutput output) {
        return new NurseResponse(
                output.id().toString(),
                PersonApiPresenter.present(output.person()),
                output.qualification(),
                text(output.trainingHours()));
    }

    public static PersonSummary present(NurseListOutput output) {
        return new PersonSummary(output.id().toString(), output.name(), output.cpf(), output.phone());
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
}
