package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisRequest;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisResponse;
import br.udesc.ceavi.progii.avicena.api.diagnosis.PrescriptionDocument;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.app.Agenda;
import br.udesc.ceavi.progii.avicena.app.Permissions;
import br.udesc.ceavi.progii.avicena.app.Section;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.FormSubmission;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class AgendaScreen extends Screen {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final AvicenaApi api;
    private final Session session;
    private final Permissions permissions;
    private final Agenda agenda;
    private final Dialogs dialogs;
    private final JLabel day = new JLabel();
    private final JLabel empty = new JLabel("No appointments on this day.");
    private final RecordTable<AppointmentSummary> table = new RecordTable<>(List.of(
            new Column<>("Time", appointment -> TIME.format(appointment.scheduledAt())),
            new Column<>("Patient", AppointmentSummary::patientName),
            new Column<>("Attended by", AgendaScreen::careTeam),
            new Column<>("Urgency", AppointmentSummary::urgency),
            new Column<>("Symptoms", AppointmentSummary::symptoms)));

    public AgendaScreen(AvicenaApi api, Session session, Agenda agenda, Dialogs dialogs) {
        super("Agenda");
        this.api = api;
        this.session = session;
        this.permissions = new Permissions(session);
        this.agenda = agenda;
        this.dialogs = dialogs;
        boolean editable = permissions.canEdit(Section.AGENDA);
        if (permissions.canPrescribe()) action("Prescription", () -> selected(this::prescribe));
        if (permissions.canDiagnose()) action("Diagnosis", () -> selected(this::diagnose));
        if (editable) {
            action("Delete", () -> selected(this::delete));
            action("Edit", () -> selected(this::edit));
            primary(action("New appointment", this::create));
        }
        table.getColumnModel().getColumn(3).setCellRenderer(new UrgencyRenderer());
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.onOpen(() -> selected(permissions.canDiagnose() ? this::diagnose : editable ? this::edit : id -> {}));

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navigation.add(button("‹", () -> show(agenda.previousDay())));
        navigation.add(button("Today", () -> show(agenda.today())));
        navigation.add(button("›", () -> show(agenda.nextDay())));
        navigation.add(day);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(navigation, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(empty, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        FormSubmission.run(() -> show(agenda.reload()), dialogs);
    }

    public RecordTable<AppointmentSummary> table() {
        return table;
    }

    public String day() {
        return day.getText();
    }

    public void create() {
        FormSubmission.run(
                () -> {
                    AppointmentForm form = form();
                    dialogs.edit(
                            "New appointment",
                            form,
                            request -> api.appointments().create(request),
                            null);
                    refresh();
                },
                dialogs);
    }

    public void edit(String id) {
        FormSubmission.run(
                () -> {
                    AppointmentForm form = form();
                    form.fill(api.appointments().get(id));
                    dialogs.edit(
                            "Appointment",
                            form,
                            request -> api.appointments().update(id, request),
                            () -> api.appointments().delete(id));
                    refresh();
                },
                dialogs);
    }

    public void delete(String id) {
        if (!dialogs.confirm("Delete this appointment? This cannot be undone.")) return;
        FormSubmission.run(() -> api.appointments().delete(id), dialogs);
        refresh();
    }

    public void diagnose(String id) {
        FormSubmission.run(
                () -> {
                    String patient = api.appointments().get(id).patientName();
                    DiagnosisForm form = new DiagnosisForm(patient);
                    Optional<DiagnosisResponse> existing = api.diagnoses().findByAppointment(id);
                    existing.ifPresent(diagnosis -> form.fill(diagnosis.data()));
                    dialogs.edit(
                            "Diagnosis · " + patient,
                            form,
                            existing.<Consumer<DiagnosisRequest>>map(diagnosis ->
                                            request -> api.diagnoses().update(diagnosis.id(), request))
                                    .orElse(request -> api.diagnoses().create(id, request)),
                            existing.<Runnable>map(
                                            diagnosis -> () -> api.diagnoses().delete(diagnosis.id()))
                                    .orElse(null));
                },
                dialogs);
    }

    public void prescribe(String id) {
        FormSubmission.run(
                () -> {
                    PrescriptionDocument document = api.diagnoses().prescribe(id, session.userId());
                    dialogs.saveFile(document.fileName()).ifPresent(file -> {
                        try {
                            Files.write(file, document.content());
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                        dialogs.open(file);
                    });
                },
                dialogs);
    }

    private AppointmentForm form() {
        return new AppointmentForm(
                Directory.of(api.patients()),
                Directory.of(api.doctors()),
                Directory.of(api.nurses()),
                agenda.date().atTime(9, 0));
    }

    private void selected(Consumer<String> action) {
        table.selected().map(AppointmentSummary::id).ifPresent(action);
    }

    private void show(List<AppointmentSummary> appointments) {
        table.show(appointments);
        day.setText(agenda.title());
        empty.setVisible(appointments.isEmpty());
    }

    private static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }

    static String careTeam(AppointmentSummary appointment) {
        return Stream.of(appointment.doctorName(), appointment.nurseName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }
}
