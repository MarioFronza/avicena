package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistRequest;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PersonForm.Fields;
import javax.swing.JTextField;

public final class ReceptionistForm {

    private ReceptionistForm() {}

    public static PersonForm<ReceptionistRequest, ReceptionistResponse> create() {
        return new PersonForm<>(ReceptionistResponse::person, form -> {
            form.section("Employment");
            JTextField workHours = form.field("workHours", "Work hours", Inputs.text("Hours per week"));
            JTextField salary = form.field("salary", "Salary", Inputs.text("0.00"));
            JTextField overtimeHours = form.field("overtimeHours", "Overtime hours", Inputs.text("0"));
            JTextField laborCardNumber = form.field("laborCardNumber", "Labor card number", Inputs.text(""));
            return new Fields<>(
                    person -> new ReceptionistRequest(
                            person,
                            workHours.getText(),
                            salary.getText(),
                            overtimeHours.getText(),
                            laborCardNumber.getText()),
                    response -> {
                        workHours.setText(response.workHours());
                        salary.setText(response.salary());
                        overtimeHours.setText(response.overtimeHours());
                        laborCardNumber.setText(response.laborCardNumber());
                    });
        });
    }
}
