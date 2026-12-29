package br.udesc.ceavi.progii.avicena.app.desktop;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.app.Agenda;
import br.udesc.ceavi.progii.avicena.app.Labels;
import br.udesc.ceavi.progii.avicena.app.Permissions;
import br.udesc.ceavi.progii.avicena.app.Section;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.AgendaScreen;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.PatientHistory;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.FormSubmission;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import br.udesc.ceavi.progii.avicena.app.desktop.people.DoctorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.NurseForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PatientForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PeopleScreen;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PeopleSection;
import br.udesc.ceavi.progii.avicena.app.desktop.people.ReceptionistForm;
import br.udesc.ceavi.progii.avicena.app.desktop.users.UsersScreen;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.time.Clock;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

public final class Workspace {

    private final Map<Section, Screen> screens = new EnumMap<>(Section.class);
    private final Map<Section, JToggleButton> buttons = new EnumMap<>(Section.class);
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel sidebar = new JPanel();
    private final ButtonGroup group = new ButtonGroup();
    private final JPanel panel = new JPanel(new BorderLayout());
    private Section current;

    public Workspace(AvicenaApi api, Session session, Clock clock, Dialogs dialogs, Runnable signOut) {
        Permissions permissions = new Permissions(session);
        brand();
        permissions
                .sections()
                .forEach(section -> add(section, screen(section, api, session, permissions, clock, dialogs)));
        footer(session, signOut);
        panel.add(sidebar, BorderLayout.WEST);
        panel.add(content, BorderLayout.CENTER);
        open(permissions.sections().getFirst());
    }

    public JComponent component() {
        return panel;
    }

    public void open(Section section) {
        current = section;
        buttons.get(section).setSelected(true);
        cards.show(content, section.name());
        screens.get(section).refresh();
    }

    public Section current() {
        return current;
    }

    public Screen screen(Section section) {
        return screens.get(section);
    }

    public Iterable<Section> sections() {
        return screens.keySet();
    }

    private void brand() {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));
        sidebar.setPreferredSize(new Dimension(200, 0));
        JLabel brand = new JLabel("Avicena");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, brand.getFont().getSize2D() + 6));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(20));
    }

    private void add(Section section, Screen screen) {
        screens.put(section, screen);
        content.add(screen.component(), section.name());
        JToggleButton button = new JToggleButton(section.label());
        button.putClientProperty("JButton.buttonType", "borderless");
        button.setHorizontalAlignment(JToggleButton.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.addActionListener(event -> open(section));
        group.add(button);
        buttons.put(section, button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void footer(Session session, Runnable signOut) {
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(new JLabel("<html><b>" + session.username() + "</b><br>"
                + session.roles().stream().sorted().map(Labels::of).collect(Collectors.joining(", "))
                + "</html>"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(Inputs.button("Sign out", signOut));
    }

    private static Screen screen(
            Section section, AvicenaApi api, Session session, Permissions permissions, Clock clock, Dialogs dialogs) {
        boolean editable = permissions.canEdit(section);
        return switch (section) {
            case AGENDA -> new AgendaScreen(api, session, new Agenda(api.appointments(), clock), dialogs);
            case PATIENTS ->
                new PeopleScreen<>(
                        new PeopleSection<>("Patients", "patient", api.patients(), PatientForm::create),
                        editable,
                        dialogs,
                        Map.of("History", patient -> history(api, patient, dialogs)));
            case DOCTORS ->
                new PeopleScreen<>(
                        new PeopleSection<>("Doctors", "doctor", api.doctors(), DoctorForm::create),
                        editable,
                        dialogs,
                        Map.of());
            case NURSES ->
                new PeopleScreen<>(
                        new PeopleSection<>("Nurses", "nurse", api.nurses(), NurseForm::create),
                        editable,
                        dialogs,
                        Map.of());
            case RECEPTIONISTS ->
                new PeopleScreen<>(
                        new PeopleSection<>(
                                "Receptionists", "receptionist", api.receptionists(), ReceptionistForm::create),
                        editable,
                        dialogs,
                        Map.of());
            case USERS -> new UsersScreen(api.users(), dialogs);
        };
    }

    private static void history(AvicenaApi api, PersonSummary patient, Dialogs dialogs) {
        FormSubmission.run(
                () -> dialogs.show(
                        "History · " + patient.name(),
                        PatientHistory.of(api.appointments().listByPatient(patient.id()))),
                dialogs);
    }
}
