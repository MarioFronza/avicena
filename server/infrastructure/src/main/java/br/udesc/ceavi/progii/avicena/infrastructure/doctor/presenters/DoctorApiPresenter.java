package br.udesc.ceavi.progii.avicena.infrastructure.doctor.presenters;

import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorResponse;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.RolePresenter;

public final class DoctorApiPresenter {

    public static final RolePresenter<DoctorRequest, DoctorResponse, Doctor, DoctorID> PRESENTER = new RolePresenter<>(
            DoctorID::unique, DoctorID::from, DoctorApiPresenter::read, DoctorApiPresenter::present);

    private DoctorApiPresenter() {}

    private static Doctor read(DoctorID id, DoctorRequest request, FormInput input) {
        return new Doctor(
                id,
                PersonApiPresenter.toPerson(request.person(), input),
                FormInput.text(request.crm()),
                FormInput.text(request.specialty()));
    }

    private static DoctorResponse present(Doctor doctor) {
        return new DoctorResponse(
                doctor.id().toString(), PersonApiPresenter.present(doctor.person()), doctor.crm(), doctor.specialty());
    }
}
