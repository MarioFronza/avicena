package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistRequest;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import javax.swing.JTextField;

public class ReceptionistForm extends PersonForm<ReceptionistRequest, ReceptionistResponse> {

    private final JTextField workHours;
    private final JTextField salary;
    private final JTextField overtimeHours;
    private final JTextField laborCardNumber;

    public ReceptionistForm() {
        form.section("Employment");
        workHours = form.field("workHours", "Work hours", Inputs.text("Hours per week"));
        salary = form.field("salary", "Salary", Inputs.text("0.00"));
        overtimeHours = form.field("overtimeHours", "Overtime hours", Inputs.text("0"));
        laborCardNumber = form.field("laborCardNumber", "Labor card number", Inputs.text(""));
    }

    @Override
    public ReceptionistRequest request() {
        return new ReceptionistRequest(
                person.data(),
                workHours.getText(),
                salary.getText(),
                overtimeHours.getText(),
                laborCardNumber.getText());
    }

    @Override
    public void fill(ReceptionistResponse response) {
        person.fill(response.person());
        workHours.setText(response.workHours());
        salary.setText(response.salary());
        overtimeHours.setText(response.overtimeHours());
        laborCardNumber.setText(response.laborCardNumber());
    }
}
