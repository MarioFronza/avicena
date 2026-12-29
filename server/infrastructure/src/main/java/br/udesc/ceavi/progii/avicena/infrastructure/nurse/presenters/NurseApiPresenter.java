package br.udesc.ceavi.progii.avicena.infrastructure.nurse.presenters;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.Values.text;

import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseResponse;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.RolePresenter;

public final class NurseApiPresenter {

    public static final RolePresenter<NurseRequest, NurseResponse, Nurse, NurseID> PRESENTER =
            new RolePresenter<>(NurseID::unique, NurseID::from, NurseApiPresenter::read, NurseApiPresenter::present);

    private NurseApiPresenter() {}

    private static Nurse read(NurseID id, NurseRequest request, FormInput input) {
        return new Nurse(
                id,
                PersonApiPresenter.toPerson(request.person(), input),
                FormInput.text(request.qualification()),
                input.integer("trainingHours", request.trainingHours()));
    }

    private static NurseResponse present(Nurse nurse) {
        return new NurseResponse(
                nurse.id().toString(),
                PersonApiPresenter.present(nurse.person()),
                nurse.qualification(),
                text(nurse.trainingHours()));
    }
}
