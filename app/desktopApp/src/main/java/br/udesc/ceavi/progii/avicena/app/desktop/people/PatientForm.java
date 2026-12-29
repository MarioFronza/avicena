package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;

public class PatientForm extends PersonForm<PatientRequest, PatientResponse> {

    @Override
    public PatientRequest request() {
        return new PatientRequest(person.data());
    }

    @Override
    public void fill(PatientResponse response) {
        person.fill(response.person());
    }
}
