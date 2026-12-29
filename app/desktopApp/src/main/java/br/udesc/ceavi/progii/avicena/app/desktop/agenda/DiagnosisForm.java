package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisRequest;
import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class DiagnosisForm implements EditorForm<DiagnosisRequest> {

    private final Form form = new Form();
    private final JTextField bloodPressure;
    private final JTextField temperature;
    private final JTextField height;
    private final JTextField weight;
    private final JTextArea notes = new JTextArea();
    private final JTextField disease;
    private final JTextArea medications = new JTextArea();
    private final JTextArea examNotes = new JTextArea();
    private final JTextArea description = new JTextArea();

    public DiagnosisForm(String patient) {
        form.section("Vital signs · " + patient);
        bloodPressure = form.field("bloodPressure", "Blood pressure", Inputs.text("12.8"));
        temperature = form.field("temperature", "Temperature (°C)", Inputs.text("36.5"));
        height = form.field("height", "Height (cm)", Inputs.text(""));
        weight = form.field("weight", "Weight (kg)", Inputs.text(""));
        form.field("notes", "Notes", Inputs.area(notes));
        form.section("Conclusion");
        disease = form.field("disease", "Disease", Inputs.text(""));
        form.field("medications", "Medications", Inputs.area(medications));
        form.field("examNotes", "Exam notes", Inputs.area(examNotes));
        form.field("description", "Description", Inputs.area(description));
    }

    public void fill(DiagnosisRequest data) {
        bloodPressure.setText(data.bloodPressure());
        temperature.setText(data.temperature());
        height.setText(data.height());
        weight.setText(data.weight());
        notes.setText(data.notes());
        disease.setText(data.disease());
        medications.setText(data.medications());
        examNotes.setText(data.examNotes());
        description.setText(data.description());
    }

    @Override
    public DiagnosisRequest request() {
        return new DiagnosisRequest(
                bloodPressure.getText(),
                temperature.getText(),
                height.getText(),
                weight.getText(),
                notes.getText(),
                disease.getText(),
                medications.getText(),
                examNotes.getText(),
                description.getText());
    }

    @Override
    public JComponent component() {
        return form.component();
    }

    @Override
    public void showErrors(Map<String, String> errors) {
        form.showErrors(errors);
    }
}
