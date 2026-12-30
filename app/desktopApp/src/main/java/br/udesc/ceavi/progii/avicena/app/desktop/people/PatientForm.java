package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PersonForm.Fields;

public final class PatientForm {

    private PatientForm() {}

    public static PersonForm<PatientRequest, PatientResponse> create() {
        return new PersonForm<>(PatientResponse::person, form -> new Fields<>(PatientRequest::new, response -> {}));
    }
}
