package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PersonForm.Fields;
import javax.swing.JTextField;

public final class NurseForm {

    private NurseForm() {}

    public static PersonForm<NurseRequest, NurseResponse> create() {
        return new PersonForm<>(NurseResponse::person, form -> {
            form.section("Qualification");
            JTextField qualification =
                    form.field("qualification", "Qualification", Inputs.text("Technician, Bachelor..."));
            JTextField trainingHours = form.field("trainingHours", "Training hours", Inputs.text("0"));
            return new Fields<>(
                    person -> new NurseRequest(person, qualification.getText(), trainingHours.getText()), response -> {
                        qualification.setText(response.qualification());
                        trainingHours.setText(response.trainingHours());
                    });
        });
    }
}
