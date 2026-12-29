package br.udesc.ceavi.progii.avicena.infrastructure.doctor.presenters;

import br.udesc.ceavi.progii.avicena.api.doctor.DoctorResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.application.doctor.retrieve.get.DoctorOutput;
import br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list.DoctorListOutput;
import br.udesc.ceavi.progii.avicena.infrastructure.person.presenters.PersonApiPresenter;

public final class DoctorApiPresenter {

    private DoctorApiPresenter() {}

    public static DoctorResponse present(DoctorOutput output) {
        return new DoctorResponse(
                output.id().toString(), PersonApiPresenter.present(output.person()), output.crm(), output.specialty());
    }

    public static PersonSummary present(DoctorListOutput output) {
        return new PersonSummary(output.id().toString(), output.name(), output.cpf(), output.phone());
    }
}
