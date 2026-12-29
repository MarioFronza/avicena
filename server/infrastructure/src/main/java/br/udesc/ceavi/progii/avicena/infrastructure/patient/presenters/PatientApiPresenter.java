package br.udesc.ceavi.progii.avicena.infrastructure.patient.presenters;

import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.RolePresenter;

public final class PatientApiPresenter {

    public static final RolePresenter<PatientRequest, PatientResponse, Patient, PatientID> PRESENTER =
            new RolePresenter<>(
                    PatientID::unique, PatientID::from, PatientApiPresenter::read, PatientApiPresenter::present);

    private PatientApiPresenter() {}

    private static Patient read(PatientID id, PatientRequest request, FormInput input) {
        return new Patient(id, PersonApiPresenter.toPerson(request.person(), input));
    }

    private static PatientResponse present(Patient patient) {
        return new PatientResponse(patient.id().toString(), PersonApiPresenter.present(patient.person()));
    }
}
