package br.udesc.ceavi.progii.avicena.infrastructure.receptionist.presenters;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.Values.text;

import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistRequest;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.RolePresenter;

public final class ReceptionistApiPresenter {

    public static final RolePresenter<ReceptionistRequest, ReceptionistResponse, Receptionist, ReceptionistID>
            PRESENTER = new RolePresenter<>(
                    ReceptionistID::unique,
                    ReceptionistID::from,
                    ReceptionistApiPresenter::read,
                    ReceptionistApiPresenter::present);

    private ReceptionistApiPresenter() {}

    private static Receptionist read(ReceptionistID id, ReceptionistRequest request, FormInput input) {
        return new Receptionist(
                id,
                PersonApiPresenter.toPerson(request.person(), input),
                new Employment(
                        input.integer("workHours", request.workHours()),
                        input.decimal("salary", request.salary()),
                        input.integer("overtimeHours", request.overtimeHours()),
                        FormInput.text(request.laborCardNumber())));
    }

    private static ReceptionistResponse present(Receptionist receptionist) {
        return new ReceptionistResponse(
                receptionist.id().toString(),
                PersonApiPresenter.present(receptionist.person()),
                text(receptionist.employment().workHours()),
                text(receptionist.employment().salary()),
                text(receptionist.employment().overtimeHours()),
                receptionist.employment().laborCardNumber());
    }
}
