package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import javax.swing.JTextField;

public class DoctorForm extends PersonForm<DoctorRequest, DoctorResponse> {

    private final JTextField crm;
    private final JTextField specialty;

    public DoctorForm() {
        form.section("Practice");
        crm = form.field("crm", "CRM", Inputs.text("Medical license number"));
        specialty = form.field("specialty", "Specialty", Inputs.text("Cardiology, Pediatrics..."));
    }

    @Override
    public DoctorRequest request() {
        return new DoctorRequest(person.data(), crm.getText(), specialty.getText());
    }

    @Override
    public void fill(DoctorResponse response) {
        person.fill(response.person());
        crm.setText(response.crm());
        specialty.setText(response.specialty());
    }
}
