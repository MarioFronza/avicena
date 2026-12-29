package br.udesc.ceavi.progii.avicena.app.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.app.Section;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PeopleScreen;
import br.udesc.ceavi.progii.avicena.e2e.E2E;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@IntegrationTest
class WorkspaceTest {

    private final AvicenaApi api = E2E.api();
    private final RecordingDialogs dialogs = new RecordingDialogs();

    @Test
    void anAdministratorSeesEverySectionStartingOnTheAgenda() {
        Workspace workspace = workspace(Role.ADMIN);

        assertEquals(List.of(Section.values()), sections(workspace));
        assertEquals(Section.AGENDA, workspace.current());
    }

    @Test
    void aReceptionistOnlySeesAgendaAndPatients() {
        Workspace workspace = workspace(Role.RECEPTIONIST);

        workspace.open(Section.PATIENTS);

        assertEquals(List.of(Section.AGENDA, Section.PATIENTS), sections(workspace));
        assertEquals(Section.PATIENTS, workspace.current());
    }

    @Test
    void patientHistoryOpensFromThePatientsScreen() {
        api.patients().create(new PatientRequest(E2E.person("Ana", "52998224725")));
        Workspace workspace = workspace(Role.DOCTOR);
        workspace.open(Section.PATIENTS);
        PeopleScreen<?, ?> patients = (PeopleScreen<?, ?>) workspace.screen(Section.PATIENTS);

        patients.runAction("History");

        assertEquals(List.of("History · Ana"), dialogs.shown);
    }

    private Workspace workspace(Role role) {
        return new Workspace(
                api, new Session("id", "user", Set.of(role)), Clock.systemDefaultZone(), dialogs, () -> {});
    }

    private static List<Section> sections(Workspace workspace) {
        List<Section> sections = new ArrayList<>();
        workspace.sections().forEach(sections::add);
        return sections;
    }
}
