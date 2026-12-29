package br.udesc.ceavi.progii.avicena.infrastructure.receptionist.presenters;

import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.get.ReceptionistOutput;
import br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.list.ReceptionistListOutput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public final class ReceptionistApiPresenter {

    private ReceptionistApiPresenter() {}

    public static ReceptionistResponse present(ReceptionistOutput output) {
        return new ReceptionistResponse(
                output.id().toString(),
                PersonApiPresenter.present(output.person()),
                text(output.employment().workHours()),
                text(output.employment().salary()),
                text(output.employment().overtimeHours()),
                output.employment().laborCardNumber());
    }

    public static PersonSummary present(ReceptionistListOutput output) {
        return new PersonSummary(output.id().toString(), output.name(), output.cpf(), output.phone());
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
}
