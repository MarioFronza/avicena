package br.udesc.ceavi.progii.avicena.app.desktop;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.app.Agenda;
import br.udesc.ceavi.progii.avicena.app.Labels;
import br.udesc.ceavi.progii.avicena.app.Permissions;
import br.udesc.ceavi.progii.avicena.app.Section;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.AgendaScreen;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.PatientHistory;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.FormSubmission;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import br.udesc.ceavi.progii.avicena.app.desktop.people.DoctorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.NurseForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PatientForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PeopleScreen;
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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

public class Workspace extends JPanel {

    private final Map<Section, Screen> screens = new EnumMap<>(Section.class);
    private final Map<Section, JToggleButton> buttons = new EnumMap<>(Section.class);
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private Section current;

    public Workspace(AvicenaApi api, Session session, Clock clock, Dialogs dialogs, Runnable signOut) {
        super(new BorderLayout());
        Permissions permissions = new Permissions(session);
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));
        sidebar.setPreferredSize(new Dimension(200, 0));
        JLabel brand = new JLabel("Avicena");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, brand.getFont().getSize2D() + 6));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(20));

        ButtonGroup group = new ButtonGroup();
        for (Section section : permissions.sections()) {
            Screen screen = screen(section, api, session, permissions, clock, dialogs);
            screens.put(section, screen);
            content.add(screen, section.name());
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
        sidebar.add(Box.createVerticalGlue());
        JLabel user = new JLabel("<html><b>" + session.username() + "</b><br>"
                + session.roles().stream().sorted().map(Labels::of).collect(Collectors.joining(", "))
                + "</html>");
        sidebar.add(user);
        sidebar.add(Box.createVerticalStrut(8));
        JButton leave = new JButton("Sign out");
        leave.addActionListener(event -> signOut.run());
        sidebar.add(leave);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        open(permissions.sections().getFirst());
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

    private static Screen screen(
            Section section, AvicenaApi api, Session session, Permissions permissions, Clock clock, Dialogs dialogs) {
        boolean editable = permissions.canEdit(section);
        return switch (section) {
            case AGENDA -> new AgendaScreen(api, session, new Agenda(api.appointments(), clock), dialogs);
            case PATIENTS -> {
                PeopleScreen<?, ?> patients =
                        new PeopleScreen<>("Patients", "patient", api.patients(), PatientForm::new, editable, dialogs);
                patients.addAction(
                        "History",
                        patient -> FormSubmission.run(
                                () -> dialogs.show(
                                        "History · " + patient.name(),
                                        PatientHistory.of(api.appointments().listByPatient(patient.id()))),
                                dialogs));
                yield patients;
            }
            case DOCTORS -> new PeopleScreen<>("Doctors", "doctor", api.doctors(), DoctorForm::new, editable, dialogs);
            case NURSES -> new PeopleScreen<>("Nurses", "nurse", api.nurses(), NurseForm::new, editable, dialogs);
            case RECEPTIONISTS ->
                new PeopleScreen<>(
                        "Receptionists", "receptionist", api.receptionists(), ReceptionistForm::new, editable, dialogs);
            case USERS -> new UsersScreen(api.users(), dialogs);
        };
    }
}
