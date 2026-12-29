package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import javax.swing.JTextField;

public class NurseForm extends PersonForm<NurseRequest, NurseResponse> {

    private final JTextField qualification;
    private final JTextField trainingHours;

    public NurseForm() {
        form.section("Qualification");
        qualification = form.field("qualification", "Qualification", Inputs.text("Technician, Bachelor..."));
        trainingHours = form.field("trainingHours", "Training hours", Inputs.text("0"));
    }

    @Override
    public NurseRequest request() {
        return new NurseRequest(person.data(), qualification.getText(), trainingHours.getText());
    }

    @Override
    public void fill(NurseResponse response) {
        person.fill(response.person());
        qualification.setText(response.qualification());
        trainingHours.setText(response.trainingHours());
    }
}
