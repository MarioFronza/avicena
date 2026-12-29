package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisResponse;
import br.udesc.ceavi.progii.avicena.api.diagnosis.PrescriptionDocument;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.app.Agenda;
import br.udesc.ceavi.progii.avicena.app.Permissions;
import br.udesc.ceavi.progii.avicena.app.Section;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import br.udesc.ceavi.progii.avicena.app.desktop.components.ScreenFrame;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class AgendaScreen implements Screen {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final AvicenaApi api;
    private final Session session;
    private final Permissions permissions;
    private Agenda agenda;
    private final Dialogs dialogs;
    private final JLabel day = new JLabel();
    private final JLabel empty = new JLabel("No appointments on this day.");
    private final RecordTable<AppointmentSummary> table = new RecordTable<>(List.of(
                    new Column<>("Time", appointment -> TIME.format(appointment.scheduledAt())),
                    new Column<>("Patient", AppointmentSummary::patientName),
                    new Column<>("Attended by", AgendaScreen::careTeam),
                    new Column<>("Urgency", AppointmentSummary::urgency),
                    new Column<>("Symptoms", AppointmentSummary::symptoms)))
            .render(3, UrgencyRenderer.create())
            .maxWidth(0, 80);
    private final ScreenFrame frame;

    public AgendaScreen(AvicenaApi api, Session session, Agenda agenda, Dialogs dialogs) {
        this.api = api;
        this.session = session;
        this.permissions = new Permissions(session);
        this.agenda = agenda;
        this.dialogs = dialogs;
        this.frame = new ScreenFrame("Agenda", body());
        boolean editable = permissions.canEdit(Section.AGENDA);
        if (permissions.canPrescribe()) frame.action("Prescription", () -> selected(this::prescribe));
        if (permissions.canDiagnose()) frame.action("Diagnosis", () -> selected(this::diagnose));
        if (editable)
            frame.action("Delete", () -> selected(this::delete))
                    .action("Edit", () -> selected(this::edit))
                    .primary("New appointment", this::create);
        table.onOpen(() -> selected(opener(editable)));
    }

    @Override
    public JComponent component() {
        return frame.component();
    }

    @Override
    public void refresh() {
        dialogs.load(agenda::reload, this::show);
    }

    public RecordTable<AppointmentSummary> table() {
        return table;
    }

    public String day() {
        return day.getText();
    }

    public void create() {
        LocalDateTime when = agenda.date().atTime(9, 0);
        dialogs.load(() -> Directories.load(api), directories -> {
            dialogs.edit("New appointment", new AppointmentForm(directories, when), api.appointments()::create, null);
            refresh();
        });
    }

    public void edit(String id) {
        LocalDateTime when = agenda.date().atTime(9, 0);
        dialogs.load(() -> new Draft(Directories.load(api), api.appointments().get(id)), draft -> {
            AppointmentForm form = new AppointmentForm(draft.directories(), when);
            form.fill(draft.appointment());
            dialogs.edit(
                    "Appointment",
                    form,
                    request -> api.appointments().update(id, request),
                    () -> api.appointments().delete(id));
            refresh();
        });
    }

    public void delete(String id) {
        if (!dialogs.confirm("Delete this appointment? This cannot be undone.")) return;
        dialogs.run(() -> api.appointments().delete(id), this::refresh);
    }

    public void diagnose(String id) {
        dialogs.load(() -> api.appointments().get(id).patientName(), patient -> chart(id, patient));
    }

    public void prescribe(String id) {
        dialogs.load(
                () -> api.diagnoses().prescribe(id, session.userId()),
                document -> dialogs.saveFile(document.fileName())
                        .ifPresent(file -> dialogs.run(() -> write(file, document), () -> dialogs.open(file))));
    }

    static String careTeam(AppointmentSummary appointment) {
        return Stream.of(appointment.doctorName(), appointment.nurseName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private void chart(String appointmentId, String patient) {
        String title = "Diagnosis · " + patient;
        DiagnosisForm form = new DiagnosisForm(patient);
        dialogs.load(
                () -> api.diagnoses().findByAppointment(appointmentId),
                existing -> existing.ifPresentOrElse(
                        diagnosis -> revise(title, form, diagnosis),
                        () -> dialogs.edit(
                                title, form, request -> api.diagnoses().create(appointmentId, request), null)));
    }

    private void revise(String title, DiagnosisForm form, DiagnosisResponse diagnosis) {
        form.fill(diagnosis.data());
        dialogs.edit(
                title,
                form,
                request -> api.diagnoses().update(diagnosis.id(), request),
                () -> api.diagnoses().delete(diagnosis.id()));
    }

    private static void write(Path file, PrescriptionDocument document) {
        try {
            Files.write(file, document.content());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Consumer<String> opener(boolean editable) {
        if (permissions.canDiagnose()) return this::diagnose;
        if (editable) return this::edit;
        return id -> {};
    }

    private JComponent body() {
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navigation.add(Inputs.button("‹", () -> dialogs.load(agenda::previousDay, this::show)));
        navigation.add(Inputs.button("Today", () -> dialogs.load(agenda::today, this::show)));
        navigation.add(Inputs.button("›", () -> dialogs.load(agenda::nextDay, this::show)));
        navigation.add(day);
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.add(navigation, BorderLayout.NORTH);
        body.add(table.component(), BorderLayout.CENTER);
        body.add(empty, BorderLayout.SOUTH);
        return body;
    }

    private void selected(Consumer<String> action) {
        table.selected().map(AppointmentSummary::id).ifPresent(action);
    }

    private void show(Agenda loaded) {
        agenda = loaded;
        table.show(loaded.appointments());
        day.setText(loaded.title());
        empty.setVisible(loaded.appointments().isEmpty());
    }

    private record Draft(Directories directories, AppointmentResponse appointment) {}
}
