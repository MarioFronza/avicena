package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PersonForm.Fields;
import javax.swing.JTextField;

public final class DoctorForm {

    private DoctorForm() {}

    public static PersonForm<DoctorRequest, DoctorResponse> create() {
        return new PersonForm<>(DoctorResponse::person, form -> {
            form.section("Practice");
            JTextField crm = form.field("crm", "CRM", Inputs.text("Medical license number"));
            JTextField specialty = form.field("specialty", "Specialty", Inputs.text("Cardiology, Pediatrics..."));
            return new Fields<>(person -> new DoctorRequest(person, crm.getText(), specialty.getText()), response -> {
                crm.setText(response.crm());
                specialty.setText(response.specialty());
            });
        });
    }
}
