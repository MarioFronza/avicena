package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentRequest;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.app.desktop.components.DateTimeInput;
import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs.Option;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextArea;

public final class AppointmentForm implements EditorForm<AppointmentRequest> {

    private final Form form = new Form();
    private final DateTimeInput scheduledAt = new DateTimeInput();
    private final JComboBox<Option> patient;
    private final JComboBox<Option> doctor;
    private final JComboBox<Option> nurse;
    private final JComboBox<Urgency> urgency;
    private final JTextArea symptoms = new JTextArea();

    public AppointmentForm(List<Option> patients, List<Option> doctors, List<Option> nurses, LocalDateTime when) {
        form.section("Appointment");
        form.field("scheduledAt", "Date and time", scheduledAt.component());
        scheduledAt.set(when);
        patient = form.field("patient", "Patient", Inputs.options(patients, true));
        urgency = form.field("urgency", "Urgency", Inputs.choice(Urgency.values(), false));
        urgency.setSelectedItem(Urgency.NOT_URGENT);
        form.section("Care team");
        doctor = form.field("doctor", "Doctor", Inputs.options(doctors, true));
        nurse = form.field("nurse", "Nurse", Inputs.options(nurses, true));
        form.section("Complaint");
        form.field("symptoms", "Symptoms", Inputs.area(symptoms));
    }

    public void fill(AppointmentResponse appointment) {
        scheduledAt.set(appointment.scheduledAt());
        Inputs.select(patient, appointment.patientId());
        Inputs.select(doctor, appointment.doctorId());
        Inputs.select(nurse, appointment.nurseId());
        urgency.setSelectedItem(appointment.urgency());
        symptoms.setText(appointment.symptoms());
    }

    @Override
    public AppointmentRequest request() {
        return new AppointmentRequest(
                scheduledAt.get(),
                Inputs.selectedId(patient),
                Inputs.selectedId(doctor),
                Inputs.selectedId(nurse),
                (Urgency) urgency.getSelectedItem(),
                symptoms.getText());
    }

    @Override
    public JComponent component() {
        return form.component();
    }

    @Override
    public void showErrors(Map<String, String> errors) {
        form.showErrors(errors);
    }

    public Form form() {
        return form;
    }
}
